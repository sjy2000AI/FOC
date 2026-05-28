package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingExportDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingQueryDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingResult;
import cn.wilmar.acrc.domain.vo.CostConfirmTrackingVO;
import cn.wilmar.acrc.service.ICostConfirmTrackingService;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.poi.CustomDateConverter;
import com.ruoyi.common.core.utils.poi.CustomDateTimeConverter;
import com.ruoyi.common.core.utils.poi.EasyExcelCellWidthStyleStrategy;
import com.ruoyi.common.core.utils.poi.EasyExcelStyleUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 费用确认流程跟进表 Service 实现类
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Slf4j
@Service
public class CostConfirmTrackingServiceImpl implements ICostConfirmTrackingService {

    private final RedisService redisService;
    private final HttpMuleService httpMuleService;

    public CostConfirmTrackingServiceImpl(RedisService redisService, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 分页查询费用确认流程跟进数据
     */
    @Override
    public CostConfirmTrackingResult pageList(CostConfirmTrackingQueryDTO queryDTO) {
        // 校验入账日期区间不能超过2年
        validateAccountingDateRange(queryDTO.getAccountingDateStart(), queryDTO.getAccountingDateEnd());

        List<Map<String, Object>> conditions = buildConditions(queryDTO);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("conditions", conditions);

        String baseUrl = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.ACRC_COST_CONFIRM_TRACKING_URL);
        String adAccount = SecurityUtils.getUsername();
        String url = baseUrl + "?ad=" + adAccount + "&pageNo=" + queryDTO.getPageNum()
                + "&pageSize=" + queryDTO.getPageSize();
        // 始终添加 showTotal 参数（资产接口仅第1页返回total，其他页不返回）
        url += "&showTotal=true";

        Map<String, String> header = buildMuleBaseHeader();
        try {
            String requestJson = JSONUtil.toJsonStr(requestBody);
            log.info("查询费用确认流程跟进表，参数：{}", requestJson);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询费用确认流程跟进表", InterfaceType.FSSC2_SERVICE);
            // 响应结构：{ pageNo, pageSize, data: [...], total? }，total 仅第1页返回
            return JSONUtil.toBean(respEntity, CostConfirmTrackingResult.class);
        } catch (Exception e) {
            log.error("查询费用确认流程跟进表异常，", e);
            throw new ServiceException("查询费用确认流程跟进表异常！" + e.getMessage());
        }
    }

    /**
     * 校验入账日期区间不能超过2年
     */
    private void validateAccountingDateRange(String startDate, String endDate) {
        if (StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)) {
            throw new ServiceException("入账日期开始和结束不能为空");
        }
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            // 计算区间是否超过2年
            if (start.plusYears(2).isBefore(end)) {
                throw new ServiceException("入账日期查询区间不能超过2年");
            }
        } catch (DateTimeParseException e) {
            throw new ServiceException("入账日期格式不正确，应为 yyyy-MM-dd");
        }
    }

    /**
     * 导出费用确认流程跟进表（自定义字段）
     * 流式导出：先查第1页获取total，然后分批查询并即时写入Excel
     * 限制：最多导出 10000 条数据
     */
    @Override
    public void export(CostConfirmTrackingExportDTO exportDTO, HttpServletResponse response) {
        // 校验入账日期区间不能超过2年
        validateAccountingDateRange(exportDTO.getAccountingDateStart(), exportDTO.getAccountingDateEnd());

        // 构建条件
        List<Map<String, Object>> conditions = buildConditions(exportDTO);
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("conditions", conditions);
        String requestJson = JSONUtil.toJsonStr(requestBody);

        String baseUrl = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.ACRC_COST_CONFIRM_TRACKING_URL);
        Map<String, String> header = buildMuleBaseHeader();

        // 每页条数
        int pageSize = 500;
        long startTime = System.currentTimeMillis();

        try {
            // 准备表头
            List<TableColumn> columns = exportDTO.getColumns();
            List<List<String>> heads = columns.stream()
                    .sorted(Comparator.comparingInt(TableColumn::getIndex))
                    .map(col -> Collections.singletonList(col.getLabel()))
                    .toList();
            List<String> fields = columns.stream()
                    .sorted(Comparator.comparingInt(TableColumn::getIndex))
                    .map(TableColumn::getKey)
                    .toList();

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("费用确认流程跟进表.xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

            try (ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream())
                    .head(heads)
                    .registerWriteHandler(new HorizontalCellStyleStrategy(
                            EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy())
                    .registerConverter(new CustomDateTimeConverter())
                    .registerConverter(new CustomDateConverter())
                    .build()) {
                WriteSheet sheet = EasyExcelFactory.writerSheet("费用确认流程跟进表").build();

                // 第1页查询，带showTotal获取总条数
                String adAccount = SecurityUtils.getUsername();
                String firstUrl = baseUrl + "?ad=" + adAccount + "&pageNo=1&pageSize=" + pageSize + "&showTotal=true";
                log.info("导出费用确认流程跟进表，第1页查询，参数：{}", requestJson);
                String firstResp = httpMuleService.doPost(firstUrl, requestJson, header,
                        "导出费用确认流程跟进表-第1页", InterfaceType.FSSC2_SERVICE);
                CostConfirmTrackingResult firstResult = JSONUtil.toBean(firstResp, CostConfirmTrackingResult.class);

                if (firstResult == null || CollUtil.isEmpty(firstResult.getData())) {
                    // 无数据，写入空表头
                    excelWriter.write(Collections.emptyList(), sheet);
                    excelWriter.finish();
                    return;
                }

                // 获取总条数并计算剩余页数
                long total = firstResult.getTotal() != null ? firstResult.getTotal() : 0;

                // 写入第1页数据
                List<List<Object>> dataList = convertToDataList(firstResult.getData(), fields);
                excelWriter.write(dataList, sheet);
                int totalLine = firstResult.getData().size();

                // 计算剩余页数
                if (total > pageSize) {
                    int totalPages = (int) ((total + pageSize - 1) / pageSize);
                    // 从第2页开始循环查询
                    for (int pageNo = 2; pageNo <= totalPages; pageNo++) {
                        String url = baseUrl + "?ad=" + adAccount + "&pageNo=" + pageNo + "&pageSize=" + pageSize;
                        log.info("导出费用确认流程跟进表，第{}页查询", pageNo);
                        String resp = httpMuleService.doPost(url, requestJson, header,
                                "导出费用确认流程跟进表-第" + pageNo + "页", InterfaceType.FSSC2_SERVICE);
                        CostConfirmTrackingResult result = JSONUtil.toBean(resp, CostConfirmTrackingResult.class);
                        if (result == null || CollUtil.isEmpty(result.getData())) {
                            break;
                        }
                        dataList = convertToDataList(result.getData(), fields);
                        excelWriter.write(dataList, sheet);
                        totalLine += result.getData().size();
                    }
                }

                excelWriter.finish();
                log.info("导出费用确认流程跟进表完成，总数据量{}，耗时{}ms", totalLine, System.currentTimeMillis() - startTime);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("导出费用确认流程跟进表异常，", e);
            throw new ServiceException("导出费用确认流程跟进表异常！" + e.getMessage());
        }
    }

    /**
     * 将VO列表转换为EasyExcel数据列表
     */
    private List<List<Object>> convertToDataList(List<CostConfirmTrackingVO> dataList, List<String> fields) {
        List<Map<String, Object>> mapList = convertDataWithFields(dataList, fields);
        return mapList.stream()
                .map(data -> fields.stream().map(data::get).toList())
                .toList();
    }

    /**
     * 根据字段列表提取数据
     */
    private List<Map<String, Object>> convertDataWithFields(List<CostConfirmTrackingVO> dataList, List<String> fields) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (CostConfirmTrackingVO item : dataList) {
            Map<String, Object> map = new HashMap<>();
            for (String field : fields) {
                Object value = getFieldValue(item, field);
                map.put(field, value);
            }
            result.add(map);
        }
        return result;
    }

    /**
     * 获取对象字段值
     */
    private Object getFieldValue(CostConfirmTrackingVO item, String field) {
        if (item == null || field == null) {
            return null;
        }
        try {
            // 使用Hutool的BeanUtil获取字段值
            return BeanUtil.getFieldValue(item, field);
        } catch (Exception e) {
            log.warn("获取字段{}值失败", field);
            return null;
        }
    }

    /**
     * 根据查询 DTO 构建资产接口条件树
     */
    private List<Map<String, Object>> buildConditions(CostConfirmTrackingQueryDTO queryDTO) {

        // 入账日期（必填，范围条件）
        List<Map<String, Object>> conditions = new ArrayList<>(buildRange("amtrcvdDate",
                queryDTO.getAccountingDateStart(), queryDTO.getAccountingDateEnd()));

        addCondition(conditions, "salesorgnztnCode", queryDTO.getSalesOrgCode());
        addCondition(conditions, "buCode", queryDTO.getBuCode());
        addCondition(conditions, "cstmrCode", queryDTO.getCustomerCode());
        addCondition(conditions, "grp", queryDTO.getGroupName());
        addCondition(conditions, "sysCode", queryDTO.getSystemCode());
        addCondition(conditions, "procTypCode", queryDTO.getProcessType());
        addCondition(conditions, "busTypCode", queryDTO.getBusinessType());
        addCondition(conditions, "busDocmntnum", queryDTO.getDocumentNo());
        addCondition(conditions, "procSts", queryDTO.getProcessStatus());
        addCondition(conditions, "reslvdSts", queryDTO.getResolveStatus());
        addCondition(conditions, "isWrongDeductionFlag", queryDTO.getWrongDeductionFlag());

        return conditions;
    }

    /** 构建资产接口请求头 */
    private Map<String, String> buildMuleBaseHeader() {
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put("Content-Type", "application/json");
        return header;
    }

    /**
     * 向条件列表添加一个条件节点（统一入口，内部自动处理空值校验与 op 类型）
     * <ul>
     *   <li>value 为 {@link List}：过滤 null 元素后逗号拼接，op = in；List 为空则跳过</li>
     *   <li>value 为 null：跳过，不构建条件</li>
     *   <li>其他类型（含空字符串）：op = eq，toString 写入</li>
     * </ul>
     */
    private void addCondition(List<Map<String, Object>> conditions, String field, Object value) {
        if (value instanceof List<?> list) {
            if (CollUtil.isEmpty(list)) {
                return;
            }
            Map<String, Object> condition = new HashMap<>();
            condition.put("field", field);
            condition.put("op", "in");
            condition.put("value", list.stream().filter(Objects::nonNull).map(Object::toString).collect(Collectors.joining(",")));
            conditions.add(condition);
        } else {
            if (value == null) {
                return;
            }
            Map<String, Object> condition = new HashMap<>();
            condition.put("field", field);
            condition.put("op", "eq");
            condition.put("value", value.toString());
            conditions.add(condition);
        }
    }

    /** 构建范围条件节点（拆为 gte/lte 两个节点） */
    private List<Map<String, Object>> buildRange(String field, String start, String end) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (StringUtils.isNotBlank(start)) {
            Map<String, Object> gte = new HashMap<>();
            gte.put("field", field);
            gte.put("op", "gte");
            gte.put("value", start);
            list.add(gte);
        }
        if (StringUtils.isNotBlank(end)) {
            Map<String, Object> lte = new HashMap<>();
            lte.put("field", field);
            lte.put("op", "lte");
            lte.put("value", end);
            list.add(lte);
        }
        return list;
    }
}
