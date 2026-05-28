package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;


/**
 * 结果区域汇总对象 regional_results_summary
 * 
 * @author kongjie
 * @date 2024-05-09
 */
@Data
//@TableName("`fop-publish-uat`.regional_results_summary")
public class RegionalResultsSummary extends BaseEntity
{
    private static final Long serialVersionUID = 1L;

    /** id */
    private String id;

    /** $column.columnComment */
    @Excel(name = "FiscalMonth")
    @TableField(value = "FiscalMonth")
    private String FiscalMonth;

    /** SAP代码 */
    @Excel(name = "SAPCode")
    @TableField(value = "SAPCode")
    private String SAPCode;

    /** 区域 */
    @Excel(name = "Region")
    @TableField(value = "Region")
    private String Region;

    /** 长期合作客户未建主数据次数；三流不一致次数 */
    @Excel(name = "NoMasterDataCount")
    @TableField(value = "NoMasterDataCount")
    private int NoMasterDataCount;

    /** 理货超期比率 */
    @Excel(name = "OverdueRate")
    @TableField(value = "OverdueRate")
    private BigDecimal OverdueRate;

    /** 未及时维护CCP对账开票规则，月末最后一天影响出票的客户数 */
    @Excel(name = "LastDayCCPImpact")
    @TableField(value = "OverdueRate")
    private int LastDayCCPImpact;

    /** 月末应开未开的发票张数（无金税发票、税分类编码缺失、购方开票信息有误） */
    @Excel(name = "UnissuedInvoices")
    @TableField(value = "UnissuedInvoices")
    private int UnissuedInvoices;

    /** 提单有效期内未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票 */
    @Excel(name = "UnshippedOrdersCount")
    @TableField(value = "UnshippedOrdersCount")
    private int UnshippedOrdersCount;

    /** 月底最后三个工作日集中上单占比 */
    @Excel(name = "Last3DaysOrderRatio")
    @TableField(value = "Last3DaysOrderRatio")
    private BigDecimal Last3DaysOrderRatio;

    /** 月底最后一天加急单量 */
    @Excel(name = "LastDayUrgentOrders")
    @TableField(value = "LastDayUrgentOrders")
    private int LastDayUrgentOrders;

    /** 月初上单要求清到上月的单量 */
    @Excel(name = "StartMonthOrdersCount")
    @TableField(value = "StartMonthOrdersCount")
    private int StartMonthOrdersCount;

    /** 退单率 */
    @Excel(name = "ReturnRate")
    @TableField(value = "ReturnRate")
    private BigDecimal ReturnRate;

    /** 物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数 */
    @Excel(name = "MaterialErrorCount")
    @TableField(value = "MaterialErrorCount")
    private int MaterialErrorCount;

    /** 关联方网银已到款未在1个工作日内确认信贷或排除的次数 */
    @Excel(name = "NetBankingUnconfirmed")
    @TableField(value = "NetBankingUnconfirmed")
    private int NetBankingUnconfirmed;

    /** 反审关单次数 */
    @Excel(name = "ReverseOrders")
    @TableField(value = "ReverseOrders")
    private int ReverseOrders;

    /** 延期月结 */
    @Excel(name = "DelayedClosing")
    @TableField(value = "DelayedClosing")
    private int DelayedClosing;

    /** 货款类AV未创建或非货款类收款未入账笔数 */
    @Excel(name = "AVNonReceipts")
    @TableField(value = "AVNonReceipts")
    private int AVNonReceipts;

    /** 关联方购销对账差异的采购订单数 */
    @Excel(name = "RelatedPartyDiscrepancies")
    @TableField(value = "RelatedPartyDiscrepancies")
    private int RelatedPartyDiscrepancies;

    /** 本月排名-长期合作客户未建主数据次数；三流不一致次数 */
    @Excel(name = "RankNoMasterDataCount")
    @TableField(value = "RankNoMasterDataCount")
    private int RankNoMasterDataCount;

    /** 本月排名-理货超期比率 */
    @Excel(name = "RankOverdueRate")
    @TableField(value = "RankOverdueRate")
    private BigDecimal RankOverdueRate;

    /** 本月排名-未及时维护CCP对账开票规则，月末最后一天影响出票的客户数 */
    @Excel(name = "RankLastDayCCPImpact")
    @TableField(value = "RankLastDayCCPImpact")
    private int RankLastDayCCPImpact;

    /** 本月排名-月末应开未开的发票张数（无金税发票、税分类编码缺失、购方开票信息有误） */
    @Excel(name = "RankUnissuedInvoices")
    @TableField(value = "RankUnissuedInvoices")
    private int RankUnissuedInvoices;

    /** 本月排名-提单创建后超3天未发货也未关闭提单，导致月末未生成系统发票；未拓展物料导致公司间发票月底未生成系统发票 */
    @Excel(name = "RankUnshippedOrdersCount")
    @TableField(value = "RankUnshippedOrdersCount")
    private int RankUnshippedOrdersCount;

    /** 本月排名-月底最后三个工作日集中上单占比 */
    @Excel(name = "RankLast3DaysOrderRatio")
    @TableField(value = "RankLast3DaysOrderRatio")
    private BigDecimal RankLast3DaysOrderRatio;

    /** 本月排名-月底最后一天加急单量 */
    @Excel(name = "RankLastDayUrgentOrders")
    @TableField(value = "RankLastDayUrgentOrders")
    private int RankLastDayUrgentOrders;

    /** 本月排名-月初上单要求清到上月的单量 */
    @Excel(name = "RankStartMonthOrdersCount")
    @TableField(value = "RankStartMonthOrdersCount")
    private int RankStartMonthOrdersCount;

    /** 本月排名-退单率 */
    @Excel(name = "RankReturnRate")
    @TableField(value = "RankReturnRate")
    private BigDecimal RankReturnRate;

    /** 本月排名-物料扣点维护有误，影响对账次数；或 业务未及时告知营运变更结算户头，导致销售订单做在原户头下，产生退票；虚拟退时，分公司营运未清晰填写“采购订单号”和“文本”，影响对账次数 */
    @Excel(name = "RankMaterialErrorCount")
    @TableField(value = "RankMaterialErrorCount")
    private int RankMaterialErrorCount;

    /** 本月排名-关联方网银已到款未在1个工作日内确认信贷或排除的次数 */
    @Excel(name = "RankNetBankingUnconfirmed")
    @TableField(value = "RankNetBankingUnconfirmed")
    private int RankNetBankingUnconfirmed;

    /** 本月排名-反审关单次数 */
    @Excel(name = "RankReverseOrders")
    @TableField(value = "RankReverseOrders")
    private int RankReverseOrders;

    /** 本月排名-延期月结 */
    @Excel(name = "RankDelayedClosing")
    @TableField(value = "RankDelayedClosing")
    private int RankDelayedClosing;

    /** 本月排名-未达项笔数 */
    @Excel(name = "RankAVNonReceipts")
    @TableField(value = "RankAVNonReceipts")
    private int RankAVNonReceipts;

    /** 本月排名-关联方购销对账差异的采购订单数 */
    @Excel(name = "RankRelatedPartyDiscrepancies")
    @TableField(value = "RankRelatedPartyDiscrepancies")
    private int RankRelatedPartyDiscrepancies;

    /** 本月排名-各事项降序得分 */
    @Excel(name = "RankIssuesDescendingScore")
    @TableField(value = "RankIssuesDescendingScore")
    private int RankIssuesDescendingScore;

    /** 总排名 */
    @Excel(name = "OverallRank")
    @TableField(value = "OverallRank")
    private int OverallRank;

    /** 乐观锁版本号 */
    private int version;

    /** 是否删除 1表示是 0表示否 */
    @TableField(value = "is_deleted")
    private String isDeleted;

}
