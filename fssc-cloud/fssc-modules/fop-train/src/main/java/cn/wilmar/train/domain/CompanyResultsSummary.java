package cn.wilmar.train.domain;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 公司结果汇总对象 company_results_summary
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Data
public class CompanyResultsSummary extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 年度月份 */
    @Excel(name = "FiscalMonth")
    private String FiscalMonth;

    /** SAP代码 */
    @Excel(name = "SAPCode")
    private String SAPCode;

    /** 公司名称 */
    @Excel(name = "CompanyName")
    private String CompanyName;

    /** 区域 */
    @Excel(name = "Region")
    private String Region;

    /** 简称 */
    @Excel(name = "Abbrev")
    private String Abbrev;

    /** 长期合作客户未建主数据次数；三流不一致次数 */
    @Excel(name = "NoMasterDataCnt")
    private Long NoMasterDataCnt;

    /** 理货超期比率 */
    @Excel(name = "OverdueRate")
    private BigDecimal OverdueRate;

    /** 未及时维护CCP对账开票规则，月末最后一天影响出票的客户数 */
    @Excel(name = "LastDayCCPImpactCnt")
    private Long LastDayCCPImpactCnt;

    /** 月末应开未开的发票张数（无金税发票、税分类编码缺失、购方开票信息有误） */
    @Excel(name = "UnissuedInvoiceCnt")
    private Long UnissuedInvoiceCnt;

    /** 提单有效期内未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票 */
    @Excel(name = "UnshippedValidityCnt")
    private Long UnshippedValidityCnt;

    /** 月底最后三个工作日集中上单占比 */
    @Excel(name = "WorkdayOrderPct")
    private BigDecimal WorkdayOrderPct;

    /** 月底最后一天加急单量 */
    @Excel(name = "LastDayUrgentOrderCnt")
    private Long LastDayUrgentOrderCnt;

    /** 月初上单要求清到上月的单量 */
    @Excel(name = "BeginMonthOrderCnt")
    private Long BeginMonthOrderCnt;

    /** 退单率 */
    @Excel(name = "CancelRate")
    private BigDecimal CancelRate;

    /** 物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数 */
    @Excel(name = "MaterialMaintErrorCnt")
    private Long MaterialMaintErrorCnt;

    /** 关联方网银已到款未在1个工作日内确认信贷或排除的次数 */
    @Excel(name = "NetBankUnconfCount")
    private Long NetBankUnconfCount;

    /** 反审关单次数 */
    @Excel(name = "RevCloseOrderCnt")
    private Long RevCloseOrderCnt;

    /** 延期月结 */
    @Excel(name = "DelayedCloseCnt")
    private Long DelayedCloseCnt;

    /** 货款类AV未创建或非货款类收款未入账笔数 */
    @Excel(name = "UnclassifiedAVCount")
    private Long UnclassifiedAVCount;

    /** 关联方购销对账差异的采购订单数 */
    @Excel(name = "RelatedPartyDiffCount")
    private Long RelatedPartyDiffCount;

    /** 本月排名-长期合作客户未建主数据次数；三流不一致次数 */
    @Excel(name = "RankNoMasterDataCnt")
    private Long RankNoMasterDataCnt;

    /** 本月排名-理货超期比率 */
    @Excel(name = "RankOverdueRate")
    private BigDecimal RankOverdueRate;

    /** 本月排名-未及时维护CCP对账开票规则，月末最后一天影响出票的客户数 */
    @Excel(name = "RankLastDayCCPImpactCnt")
    private Long RankLastDayCCPImpactCnt;

    /** 本月排名-月末应开未开的发票张数（无金税发票、税分类编码缺失、购方开票信息有误） */
    @Excel(name = "RankUnissuedInvoiceCnt")
    private Long RankUnissuedInvoiceCnt;

    /** 本月排名-提单创建后超3天未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票 */
    @Excel(name = "RankUnshippedValidityCnt")
    private Long RankUnshippedValidityCnt;

    /** 本月排名-月底最后三个工作日集中上单占比 */
    @Excel(name = "RankWorkdayOrderPct")
    private BigDecimal RankWorkdayOrderPct;

    /** 本月排名-月底最后一天加急单量 */
    @Excel(name = "RankLastDayUrgentOrderCnt")
    private Long RankLastDayUrgentOrderCnt;

    /** 本月排名-月初上单要求清到上月的单量 */
    @Excel(name = "RankBeginMonthOrderCnt")
    private Long RankBeginMonthOrderCnt;

    /** 本月排名-退单率 */
    @Excel(name = "RankCancelRate")
    private BigDecimal RankCancelRate;

    /** 本月排名-物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数 */
    @Excel(name = "RankMaterialMaintErrorCnt")
    private Long RankMaterialMaintErrorCnt;

    /** 本月排名-关联方网银已到款未在1个工作日内确认信贷或排除的次数 */
    @Excel(name = "RankNetBankUnconfCount")
    private Long RankNetBankUnconfCount;

    /** 本月排名-反审关单次数 */
    @Excel(name = "RankRevCloseOrderCnt")
    private Long RankRevCloseOrderCnt;

    /** 本月排名-延期月结 */
    @Excel(name = "RankDelayedCloseCnt")
    private Long RankDelayedCloseCnt;

    /** 本月排名-未达项笔数 */
    @Excel(name = "RankUnclassifiedAVCount")
    private Long RankUnclassifiedAVCount;

    /** 本月排名-关联方购销对账差异的采购订单数 */
    @Excel(name = "RankRelatedPartyDiffCount")
    private Long RankRelatedPartyDiffCount;

    /** 本月排名-各事项降序得分 */
    @Excel(name = "RankIssuesScore")
    private Long RankIssuesScore;

    /** 总排名 */
    @Excel(name = "OverallRank")
    private Long OverallRank;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
