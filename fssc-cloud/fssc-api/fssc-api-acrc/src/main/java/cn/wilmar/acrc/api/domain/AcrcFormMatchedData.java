package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 对账平台_已匹配数据
 * @TableName acrc_form_matched_data
 */
@TableName(value ="acrc_form_matched_data")
@Data
public class AcrcFormMatchedData extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对账状态
     */
    private String acctStatus;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 匹配单号
     */
    private String matchNo;

    /**
     * 生产线
     */
    private String prodLine;

    /**
     * 送达方
     */
    private String sendTo;

    /**
     * 送达方名称
     */
    private String sendToTxt;

    /**
     * 客户编码
     */
    private String cust;

    /**
     * 客户描述
     */
    private String custTxt;

    /**
     * 虚拟单号
     */
    private String virtualNo;

    /**
     * 销售订单号
     */
    private String salesNo;

    /**
     * 提单号
     */
    private String bolNo;

    /**
     * 物料号
     */
    private String mrtl;

    /**
     * 物料描述
     */
    private String mrtlTxt;

    /**
     * 物料中类
     */
    private String mrtlClass;

    /**
     * 币种
     */
    private String crcy;

    /**
     * 币种描述
     */
    private String crcyTxt;

    /**
     * 我方数据-折前金额（未税）
     */
    private BigDecimal priceBefDiscExtax;

    /**
     * 我方数据-折后金额（未税）
     */
    private BigDecimal priceAftDiscExtax;

    /**
     * 我方数据-折前金额（含税）
     */
    private BigDecimal priceBefDisc;

    /**
     * 我方数据-折后金额（含税）
     */
    private BigDecimal priceAftDisc;

    /**
     * zdf反馈金额
     */
    private BigDecimal zdfPrice;

    /**
     * 结算单
     */
    private String stmtNo;

    /**
     * 结算单含税金额
     */
    private BigDecimal stmtAmt;

    /**
     * 结算单核对总金额
     */
    private BigDecimal stmtTotalAmt;

    /**
     * 门店
     */
    private String store;

    /**
     * 采购订单号
     */
    private String poNo;

    /**
     * 收货号
     */
    private String mrNo;

    /**
     * 上传销售订单
     */
    private String upldSalesNo;

    /**
     * 上传提单
     */
    private String upldBolNo;

    /**
     * 商品编码
     */
    private String goods;

    /**
     * 商品描述
     */
    private String goodsTxt;

    /**
     * 对方数据-折前金额（未税）
     */
    private BigDecimal priceBefDiscExtax1;

    /**
     * 对方数据-折后金额（未税）
     */
    private BigDecimal priceAftDiscExtax1;

    /**
     * 对方数据-折前金额（含税）
     */
    private BigDecimal priceBefDisc1;

    /**
     * 对方数据-折后金额（含税）
     */
    private BigDecimal priceAftDisc1;

    /**
     * 抓取账号
     */
    private String fetchNo;

    /**
     * 备注
     */
    private String comments;

    /**
     * 含税总金额差额
     */
    private BigDecimal totalDiffAmt;

    /**
     * 差异承担方
     */
    private String bearer;

    /**
     * 对账状态描述
     */
    private String acctStatusTxt;

    /**
     * 客户采购订单号
     */
    private String sapPoNo;

    /**
     * 客户收货号
     */
    private String sapMrNo;

    /**
     * 客户新采购订单号
     */
    private String sapNewPoNo;

    /**
     * 数据更新标记
     */
    private String isUpdate;

    /**
     * 费用单号
     */
    private String expenseNo;

    /**
     * 事业部代码
     */
    private String bu;

    /**
     * 事业部名称
     */
    private String buTxt;

    /**
     * 已传输sap标记
     */
    private String sendToSap;

    /**
     * sap返回消息
     */
    private String sapMsg;

    /**
     * 已传输sap标记描述
     */
    private String sendToSapTxt;

    /**
     * 卖场网站删除标记
     */
    private String slDele;

    /**
     * 差异数量
     */
    private BigDecimal cysl;

    /**
     * 匹配原因
     */
    private String mtchReason;

    /**
     * 匹配原因描述
     */
    private String mtchReasonTxt;

    /**
     * 强制匹配时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date mtchTime;

    /**
     * 强匹备注
     */
    private String mtchReasonRemark;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}