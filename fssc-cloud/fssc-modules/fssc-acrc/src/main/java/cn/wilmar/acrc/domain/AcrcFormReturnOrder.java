package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 云砺财务基础数据-退货单
 * @TableName acrc_form_return_order
 */
@TableName(value ="acrc_form_return_order")
@Data
public class AcrcFormReturnOrder implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务Id
     */
    private String pBusinessId;

    /**
     * 售达方编码
     */
    private String sSoldToCode;

    /**
     * 售达方名称
     */
    private String sSoldToName;

    /**
     * 送达方编码
     */
    private String sShipToCode;

    /**
     * 送达方名称
     */
    private String sShipToName;

    /**
     * 销售公司编码
     */
    private String sCompanyCode;

    /**
     * 销售公司名称
     */
    private String sCompanyName;

    /**
     * 销售组织编码
     */
    private String sSalesOrganizationCode;

    /**
     * 销售组织名称
     */
    private String sSalesOrganizationName;

    /**
     * 商超账号
     */
    private String collectionAccount;

    /**
     * 数据MD5
     */
    private String pDataMd5;

    /**
     * 零售商编码
     */
    private String purchaseRetailerId;

    /**
     * 零售商描述
     */
    private String purchaseRetailerName;

    /**
     * 单据转换状态 0-未转换 1-转换失败 2-转换成功
     */
    private String transState;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 版本号
     */
    private String versionNo;

    /**
     * 系统单据编号
     */
    private String pSysNo;

    /**
     * 采集时间
     */
    private Date collectionDate;

    /**
     * 退货单据编号
     */
    private String rtvOrderNo;

    /**
     * 业态编码
     */
    private String purchaseBusinessTypeNo;

    /**
     * 业态名称
     */
    private String purchaseBusinessTypeName;

    /**
     * 区域编码
     */
    private String regionCode;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 购方门店编码
     */
    private String purchaseStoreCode;

    /**
     * 购方门店名称
     */
    private String purchaseStoreName;

    /**
     * 购方门店GLN
     */
    private String purchaseStoreGln;

    /**
     * 物流模式
     */
    private String logisticsMode;

    /**
     * 销方编码
     */
    private String sellerCode;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 退货通知单号
     */
    private String returnNoticeNo;

    /**
     * 退货日期
     */
    private Date rtvDate;

    /**
     * 退货数量
     */
    private BigDecimal rtvQty;

    /**
     * 退货金额（含税）
     */
    private BigDecimal rtvAmt;

    /**
     * 退货金额（不含税）
     */
    private BigDecimal rtvAmtWithOutTax;

    /**
     * 退货单状态
     */
    private String rtvStatus;

    /**
     * 发货日期
     */
    private Date deliveryDate;

    /**
     * 退货单取消日期
     */
    private Date rtvCancelDate;

    /**
     * 收货单号
     */
    private String receiveNo;

    /**
     * 采购订单编号
     */
    private String poNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 结算单号
     */
    private String statementNo;

    /**
     * 结算状态
     */
    private String statementStatus;

    /**
     * 结算方式
     */
    private String settlementCode;

    /**
     * 退货方式
     */
    private String rtvMode;

    /**
     * 退货原因类型
     */
    private String rtvReasonType;

    /**
     * 退货原因
     */
    private String rtvReason;

    /**
     * 采购合同号
     */
    private String purContractNo;

    /**
     * 审批日期
     */
    private Date approveDate;

    /**
     * 退货人
     */
    private String returner;

    /**
     * 退货单类型
     */
    private String rtvType;

    /**
     * 采购订单类别
     */
    private String poCategory;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}