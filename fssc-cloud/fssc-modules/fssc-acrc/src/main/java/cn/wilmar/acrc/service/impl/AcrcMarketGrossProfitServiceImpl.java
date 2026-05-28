package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.AcrcFormGrossProfitLog;
import cn.wilmar.acrc.domain.AcrcMarketGrossProfit;
import cn.wilmar.acrc.domain.DataApiResponse;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.dto.MaterialGrossProfitDTO;
import cn.wilmar.acrc.domain.vo.AcrcMarketGrossProfitVO;
import cn.wilmar.acrc.domain.vo.MaterialGrossProfitFilterVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.mapper.AcrcMarketGrossProfitMapper;
import cn.wilmar.acrc.service.IAcrcFormGrossProfitLogService;
import cn.wilmar.acrc.service.IAcrcMarketGrossProfitService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormLoanService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_market_gross_profit(数据平台营销毛利表)】的数据库操作Service实现
 * @createDate 2025-06-23 11:00:21
 */
@Slf4j
@Service
public class AcrcMarketGrossProfitServiceImpl extends ServiceImpl<AcrcMarketGrossProfitMapper, AcrcMarketGrossProfit>
        implements IAcrcMarketGrossProfitService {

    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    private final IAcrcFormGrossProfitLogService profitLogService;

    private final ICommCcpHeadService commCcpHeadService;

    private final IDiffFormLoanService loanService;

    @Autowired
    public AcrcMarketGrossProfitServiceImpl(RedisService redisService,
                                            HttpMuleService httpMuleService,
                                            IAcrcFormGrossProfitLogService profitLogService,
                                            ICommCcpHeadService commCcpHeadService,
                                            IDiffFormLoanService loanService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
        this.profitLogService = profitLogService;
        this.commCcpHeadService = commCcpHeadService;
        this.loanService = loanService;
    }

    @Override
    public void getAcrcMarketGrossProfits(AcrcMarketGrossProfitVO acrcMarketGrossProfitVO) {
        // 使用不可变分页参数副本
        final int pageSize = 500;
        try {
            //先是根据年月删除数据
            SpringUtils.getAopProxy(this).removeByMonth(acrcMarketGrossProfitVO.getYearMonth());
            int pageNo = 1;
            boolean hasMoreData = true;
            while (hasMoreData) {
                acrcMarketGrossProfitVO.setPageNo(pageNo++);
                acrcMarketGrossProfitVO.setPageSize(pageSize);
                DataApiResponse<AcrcMarketGrossProfit> data = getAcrcMarketGrossProfitsFromDp(acrcMarketGrossProfitVO);
                if (data == null || CollUtil.isEmpty(data.getData())) {
                    hasMoreData = false;
                } else {
                    //数据量太大，循环保存，不要全部查询完再保存
                    SpringUtils.getAopProxy(this).saveBatch(data.getData());
                    // 根据实际API特性判断是否继续分页（示例逻辑）
                    hasMoreData = data.getData().size() == pageSize;
                }
            }
        } catch (Exception e) {
            log.error("营销毛利数据同步失败", e);
            throw new ServiceException("营销毛利数据同步失败!");
        }
    }

    private DataApiResponse<AcrcMarketGrossProfit> getAcrcMarketGrossProfitsFromDp(AcrcMarketGrossProfitVO acrcMarketGrossProfitVO) {
        //获取mule接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_ACRC_MARKET_GROSS_PROFIT);
        if (StringUtils.isEmpty(url)) {
            return null;
        }
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_DP);
        headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.DP_MARKET_GROSS_PROFIT.getServiceName());
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        Map<String, Object> params = BeanUtil.beanToMap(acrcMarketGrossProfitVO);
        String response = httpMuleService.doGet(url, params, headers, MuleServiceNameAcrcEnum.DP_MARKET_GROSS_PROFIT.getServiceDescription(), InterfaceType.DP_MDM);
        if (StringUtils.isNotEmpty(response)) {
            return JSONUtil.toBean(response, new TypeReference<>() {
            }, true);
        }
        return null;
    }

    @Slave
    @Override
    public List<AcrcMarketGrossProfit> listByConditions(AcrcMarketGrossProfitVO acrcMarketGrossProfitVO) {
        return list(
                Wrappers.<AcrcMarketGrossProfit>lambdaQuery()
                        .eq(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getYearMonth()), AcrcMarketGrossProfit::getYearMonth, acrcMarketGrossProfitVO.getYearMonth())
                        .eq(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getBusinessCode()), AcrcMarketGrossProfit::getBusinessCode, acrcMarketGrossProfitVO.getBusinessCode())
                        .eq(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getCustomerCode()), AcrcMarketGrossProfit::getCustomerCode, acrcMarketGrossProfitVO.getCustomerCode())
                        .in(CollUtil.isNotEmpty(acrcMarketGrossProfitVO.getMaterialCode()), AcrcMarketGrossProfit::getMaterialCode, acrcMarketGrossProfitVO.getMaterialCode())
                        .like(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getMaterialName()), AcrcMarketGrossProfit::getMaterialName, acrcMarketGrossProfitVO.getMaterialName())
                        .in(CollUtil.isNotEmpty(acrcMarketGrossProfitVO.getProductLineCode()), AcrcMarketGrossProfit::getProductLineCode, acrcMarketGrossProfitVO.getProductLineCode())
                        .like(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getProductLineName()), AcrcMarketGrossProfit::getProductLineName, acrcMarketGrossProfitVO.getProductLineName())
                        .in(CollUtil.isNotEmpty(acrcMarketGrossProfitVO.getProjectTeamCode()), AcrcMarketGrossProfit::getProjectTeamCode, acrcMarketGrossProfitVO.getProjectTeamCode())
                        .like(StringUtils.isNotEmpty(acrcMarketGrossProfitVO.getProjectTeamName()), AcrcMarketGrossProfit::getProjectTeamName, acrcMarketGrossProfitVO.getProjectTeamName())
                        .in(CollUtil.isNotEmpty(acrcMarketGrossProfitVO.getBrandCode()), AcrcMarketGrossProfit::getBrandCode, acrcMarketGrossProfitVO.getBrandCode())
        );
    }

    @Transactional
    @Override
    public boolean saveMarketGrossProfits(List<AcrcMarketGrossProfit> acrcMarketGrossProfits) {
        //获取年月信息
        List<String> yearMonthList = acrcMarketGrossProfits.stream()
                .map(AcrcMarketGrossProfit::getYearMonth)
                .toList();
        SpringUtils.getAopProxy(this).remove(Wrappers.<AcrcMarketGrossProfit>lambdaQuery()
                .in(AcrcMarketGrossProfit::getYearMonth, yearMonthList));
        return SpringUtils.getAopProxy(this).saveBatch(acrcMarketGrossProfits);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveGrossProfitsLog(String businessId) {
        // 提前检查业务ID有效性
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }

        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isEmpty(commHead)) {
            return true;
        }

        String procType = commHead.getProcType();
        //特定流程才回写
        if (!StringUtils.equals(procType, AcrcProcTypeEnum.AR05.getProcType())) {
            return true;
        }

        String batchNo = commHead.getBatchNo();
        String bukrs = commHead.getBukrs();

        List<DiffFormLoan> loanList = loanService.list(
                new LambdaQueryWrapper<DiffFormLoan>()
                        .eq(DiffFormLoan::getBusinessId, businessId)
        );

        if (CollUtil.isEmpty(loanList)) {
            return true;
        }

        //从物料主数据获取产线，项目组信息
        List<String> wlList = loanList.stream().map(DiffFormLoan::getMrtl).distinct().toList();
        Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(wlList);

        //获取归属项目组
        Map<String, String> projectGrpMap = TicketDiscountUtils.getProjectTeamMap();
        //获取物料组产线
        Map<String, String> mtrlGrpMap = TicketDiscountUtils.getAllSapDivision();

        // 第一步：创建临时Map用于合并相同key的记录
        Map<String, AcrcFormGrossProfitLog> logMap = new HashMap<>();

        for (DiffFormLoan loan : loanList) {
            MdmSapMaterialHead matHead = matHeadMap.getOrDefault(loan.getMrtl(), new MdmSapMaterialHead());

            // 创建唯一key
            String key = String.format("%s-%s-%s-%s",
                    batchNo,
                    loan.getMrtl(),
                    matHead.getSpart(),
                    matHead.getZgsx());

            // 计算usedAmount
            BigDecimal usedAmount = StringUtils.isNotEmpty(loan.getOrderType()) &&
                    loan.getOrderType().contains(AcrcConstant.ORDER_TYPE_SUFFIX_DEBIT) ?
                    NumberUtil.nullToZero(loan.getPriceAftDisc()).negate() :
                    NumberUtil.nullToZero(loan.getPriceAftDisc());

            // 如果map中已存在该key，则累加usedAmount
            if (logMap.containsKey(key)) {
                AcrcFormGrossProfitLog existingLog = logMap.get(key);
                existingLog.setUsedAmount(existingLog.getUsedAmount().add(usedAmount));
            } else {
                // 否则创建新记录
                AcrcFormGrossProfitLog log = new AcrcFormGrossProfitLog();
                log.setBatchNo(batchNo);
                log.setCompanyCode(bukrs);
                log.setMaterialCode(loan.getMrtl());
                log.setProductGroup(matHead.getSpart());
                log.setProductGroupTxt(mtrlGrpMap.get(matHead.getSpart()));
                log.setProjectTeam(matHead.getZgsx());
                log.setProjectTeamTxt(projectGrpMap.get(matHead.getZgsx()));
                log.setUsedAmount(usedAmount);
                log.setStatus(0);
                // 添加businessId以便后续删除
                log.setBusinessId(businessId);

                logMap.put(key, log);
            }
        }

        // 转换为List
        List<AcrcFormGrossProfitLog> logList = new ArrayList<>(logMap.values());

        // 批量操作
        List<AcrcFormGrossProfitLog> profitLogList = profitLogService.list(new LambdaQueryWrapper<AcrcFormGrossProfitLog>()
                .eq(AcrcFormGrossProfitLog::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(profitLogList) && !profitLogService.deleteByBizId(businessId)) {
            log.error("单据号{}删除原有利润记录失败", businessId);
            throw new ServiceException("删除原有利润记录失败");
        }

        return profitLogService.saveOrUpdateBatch(logList);
    }

    @Slave
    @Override
    public List<MaterialGrossProfitDTO> queryMaterialGrossProfit(MaterialGrossProfitFilterVO filter) {
        if (ObjectUtil.isEmpty(filter)) {
            return CollUtil.toList();
        }
        //公司代码
        String bukrs = filter.getBukrs();
        //项目组
        String projectGrp = filter.getProjectGrp();
        //产线
        String productLine = filter.getProductLine();
        //物料代码清单
        List<String> wlList = filter.getWlList();

        List<AcrcMarketGrossProfit> list = list(
                Wrappers.<AcrcMarketGrossProfit>lambdaQuery()
                        .eq(StringUtils.isNotEmpty(bukrs), AcrcMarketGrossProfit::getCompanyCode, bukrs)
                        .eq(StringUtils.isNotEmpty(productLine), AcrcMarketGrossProfit::getProductLineCode, productLine)
                        .eq(StringUtils.isNotEmpty(projectGrp), AcrcMarketGrossProfit::getProjectTeamCode, projectGrp)
                        .in(CollUtil.isNotEmpty(wlList), AcrcMarketGrossProfit::getMaterialCode, wlList)
        );

        if (CollUtil.isEmpty(list)) {
            return CollUtil.toList();
        }

        //从物料主数据获取物料属性信息
        Map<String, MdmSapMaterialAttr> matAttrMap = BatchFormUtils.getMaterialAttrMap(wlList);

        return list.stream().filter(
                        //排除流通型
                        profit -> !StringUtils.equals(AcrcConstant.MANAGEMENT_TYPE_CODE_CIRCULATION,
                                matAttrMap.getOrDefault(profit.getMaterialCode(), new MdmSapMaterialAttr()).getManagementTypeCode()))
                .map(profit -> {
                    MaterialGrossProfitDTO dto = new MaterialGrossProfitDTO();
                    //公司代码
                    dto.setBukrs(profit.getCompanyCode());
                    //物料代码
                    dto.setMatnr(profit.getMaterialCode());
                    //物料名称
                    dto.setMaktx(profit.getMaterialName());
                    //可用毛利
                    dto.setGrossProfit(NumberUtil.nullToZero(profit.getSalesIncome()));
                    //产线
                    dto.setProductLine(profit.getProductLineCode());
                    //项目组
                    dto.setProjectGroup(profit.getProjectTeamCode());
                    //产品管理类型
                    dto.setPmType(null);
                    //行项目序号
                    dto.setItemIndex(0);
                    //已使用金额
                    dto.setUsedAmount(NumberUtil.nullToZero(profit.getSalesCost()));
                    //剩余可用金额：可用毛利-已使用金额
                    dto.setRestAmount(NumberUtil.sub(dto.getGrossProfit(), dto.getUsedAmount()));
                    //版本号
                    dto.setVn(0);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public boolean removeByMonth(String yearmonth) {
        return this.lambdaUpdate()
                .eq(AcrcMarketGrossProfit::getYearMonth, yearmonth)
                .remove();
    }

    @Override
    public boolean saveBatch(List<AcrcMarketGrossProfit> acrcMarketGrossProfits) {
        return getBaseMapper().saveBatch(acrcMarketGrossProfits);
    }
}




