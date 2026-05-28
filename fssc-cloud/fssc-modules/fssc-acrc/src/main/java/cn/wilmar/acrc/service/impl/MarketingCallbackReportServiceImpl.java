package cn.wilmar.acrc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackConditionDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackMuleRequestDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackMuleResponseDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackQueryDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackRecordDTO;
import cn.wilmar.acrc.service.IMarketingCallbackReportService;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author codex
 * @date 2026/03/31
 */
@Slf4j
@Service
public class MarketingCallbackReportServiceImpl implements IMarketingCallbackReportService {

    private static final String QUERY_DESC = "营销回调报表查询";
    private static final String PARAM_AD = "clientPermissions";

    /** 导出分页拉取每页条数，与 Mule 约定一致 */
    private static final int EXPORT_PAGE_SIZE = 1000;

    /** 导出最大分页次数（与 EXPORT_PAGE_SIZE 相乘为理论最大拉取条数，另受 MAX_EXPORT_ROWS 约束） */
    private static final int MAX_EXPORT_PAGES = 500;

    /** 导出最大行数上限，防止内存与 Excel 体积过大 */
    private static final int MAX_EXPORT_ROWS = 500_000;

    private static final String MSG_CONDITIONS_REQUIRED = "营销回调报表查询条件不能为空，请至少填写一项筛选条件后再查询或导出";

    private final HttpMuleService httpMuleService;
    private final RedisService redisService;

    @Autowired
    public MarketingCallbackReportServiceImpl(HttpMuleService httpMuleService,
                                              RedisService redisService) {
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
    }

    @Override
    public MarketingCallbackMuleResponseDTO queryPage(MarketingCallbackQueryDTO query) {
        // 无条件查询会触发大数据量风险，先统一校验查询条件
        validateQuery(query);
        int pageNo = query.getPageNo() == null || query.getPageNo() <= 0 ? 1 : query.getPageNo();
        int pageSize = query.getPageSize() == null || query.getPageSize() <= 0 ? 20 : query.getPageSize();
        MarketingCallbackMuleResponseDTO response = invokeMule(query.getConditions(), pageNo, pageSize);
        if (response == null) {
            return buildEmpty(pageNo, pageSize);
        }
        fillSerialNo(response.getData(), pageNo, pageSize);
        response.setPageNo(pageNo);
        response.setPageSize(pageSize);
        return response;
    }

    @Override
    public List<MarketingCallbackRecordDTO> queryAllForExport(MarketingCallbackQueryDTO query) {
        validateQuery(query);
        List<MarketingCallbackRecordDTO> all = new ArrayList<>();
        // 通过最大页数 + 最大行数双重保护，防止极端情况下长时间拉取或 OOM
        for (int pageNo = 1; pageNo <= MAX_EXPORT_PAGES; pageNo++) {
            MarketingCallbackMuleResponseDTO response = invokeMule(query.getConditions(), pageNo, EXPORT_PAGE_SIZE);
            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                break;
            }
            List<MarketingCallbackRecordDTO> batch = response.getData();
            int remaining = MAX_EXPORT_ROWS - all.size();
            if (remaining <= 0) {
                log.warn("营销回调报表导出已达最大行数上限 {}，已停止拉取", MAX_EXPORT_ROWS);
                break;
            }
            if (batch.size() > remaining) {
                all.addAll(batch.subList(0, remaining));
                log.warn("营销回调报表导出已达最大行数上限 {}，本页已截断", MAX_EXPORT_ROWS);
                break;
            }
            all.addAll(batch);
            if (batch.size() < EXPORT_PAGE_SIZE) {
                // 小于分页大小视为最后一页
                break;
            }
            if (pageNo == MAX_EXPORT_PAGES) {
                log.warn("营销回调报表导出已达最大分页次数 {}，若数据未完全导出请缩小查询条件", MAX_EXPORT_PAGES);
            }
        }
        fillSerialNo(all, 1, all.size() == 0 ? 1 : all.size());
        return all;
    }

    /**
     * 查询与导出均要求至少一条有效筛选条件，避免无条件下全量拉取导致 OOM。
     */
    private void validateQuery(MarketingCallbackQueryDTO query) {
        if (query == null) {
            throw new ServiceException(MSG_CONDITIONS_REQUIRED);
        }
        List<MarketingCallbackConditionDTO> conditions = query.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            throw new ServiceException(MSG_CONDITIONS_REQUIRED);
        }
        boolean hasValue = conditions.stream()
                .anyMatch(c -> c != null && StringUtils.isNotBlank(c.getValue()));
        if (!hasValue) {
            throw new ServiceException(MSG_CONDITIONS_REQUIRED);
        }
    }

    private MarketingCallbackMuleResponseDTO invokeMule(List<MarketingCallbackConditionDTO> conditions, int pageNo, int pageSize) {
        try {
            Map<String, String> headers = buildHeaders();
            MarketingCallbackMuleRequestDTO requestDTO = new MarketingCallbackMuleRequestDTO();
            requestDTO.setConditions(conditions);
            String body = JSONUtil.toJsonStr(requestDTO);
            String queryUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_MARKETING_CALLBACK);
            // showTotal=true：由上游返回总量信息，便于前端/调用方感知是否还有下一页
            String adAccount = SecurityUtils.getUsername();
            String requestUrl = String.format("%s?ad=%s&pageNo=%d&pageSize=%d&showTotal=true", queryUrl, adAccount, pageNo, pageSize);
            String responseText = httpMuleService.doPost(requestUrl, body, headers, QUERY_DESC, InterfaceType.DP_MDM);
            if (responseText == null || responseText.isBlank()) {
                return null;
            }
            return JSONUtil.toBean(responseText, JSONConfig.create().setIgnoreCase(true), MarketingCallbackMuleResponseDTO.class);
        } catch (Exception e) {
            log.error("营销回调报表调用Mule异常", e);
            return null;
        }
    }

    private Map<String, String> buildHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("submit_time", DateUtil.format(DateUtil.date(), "yyyy-M-d HH:mm:ss"));
        headers.put("source_sys_id", MuleHeaderContants.SYS_CCP);
        headers.put("trans_id", IdUtil.fastUUID());
        return headers;
    }

    private void fillSerialNo(List<MarketingCallbackRecordDTO> data, int pageNo, int pageSize) {
        if (data == null || data.isEmpty()) {
            return;
        }
        // 序号按分页偏移连续生成，确保翻页后展示不重复
        int start = Math.max((pageNo - 1) * pageSize + 1, 1);
        AtomicInteger serialNo = new AtomicInteger(start);
        data.forEach(item -> item.setSerialNo(serialNo.getAndIncrement()));
    }

    private MarketingCallbackMuleResponseDTO buildEmpty(int pageNo, int pageSize) {
        MarketingCallbackMuleResponseDTO response = new MarketingCallbackMuleResponseDTO();
        response.setPageNo(pageNo);
        response.setPageSize(pageSize);
        response.setTotal(0L);
        response.setData(new ArrayList<>());
        return response;
    }
}

