package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 借贷项抬头/明细信息;dz08,dz09借贷项抬头/明细信息
 * @author xinpu
 * @TableName diff_form_loan
 */
@TableName(value = "diff_form_loan")
@Data
public class DiffFormLoan implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务单号
     */
    private String businessId;

    /**
     * 行项目编码
     */
    private Integer itemNum;

    /**
     * 差异数据的序号
     */
    private Long procId;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 分组编码
     */
    private Integer groupNo;

    /**
     * 销售组织
     */
    private String salesOrg;

    /**
     * 销售组织名称
     */
    private String salesOrgTxt;

    /**
     * 事业部
     */
    private String bu;

    /**
     * 分销渠道
     */
    private String vtweg;

    /**
     * 分销渠道名称
     */
    private String vtwegTxt;

    /**
     * 信贷控制范围-事业部（产线）
     */
    private String kkber;

    /**
     * 信贷控制范围名称
     */
    private String kkberTxt;

    /**
     * 生产线-产品组
     */
    private String prodLine;

    /**
     * 生产线名称
     */
    private String prodLineTxt;
    /**
     * 销售订单
     */
    private String salesOrder;
    /**
     * 销售订单行项目
     */
    private String salesOrderItem;

    /**
     * 系统发票号
     */
    private String sysInvoice;

    /**
     * 系统发票行项目号
     */
    private String invoiceItem;

    /**
     * 发票金额
     */
    private BigDecimal invoiceAmount;

    /**
     * sap扣点比例
     */
    private BigDecimal deductPoint;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;
    /**
     * 订单原因
     */
    private String orderReason;

    /**
     * 订单原因描述
     */
    private String orderReasonTxt;

    /**
     * 对账差异金额
     */
    private BigDecimal diffAmount;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 折前金额（含税）
     */
    private BigDecimal priceBefDisc;

    /**
     * 折后金额（含税）
     */
    private BigDecimal priceAftDisc;

    /**
     * 销售单位
     */
    private String salesUnit;

    /**
     * 客户
     */
    private String cust;

    /**
     * 客户名称
     */
    private String custTxt;

    /**
     * 物料
     */
    private String mrtl;

    /**
     * 物料名称
     */
    private String mrtlTxt;

    /**
     * 币种
     */
    private String currency;

    /**
     * 送达方
     */
    private String sendTo;

    /**
     * 厂编编码
     */
    private String csCode;

    /**
     * 厂编描述
     */
    private String csText;

    /**
     * 装运类型
     */
    private String shipType;

    /**
     * 装运条件
     */
    private String shipCond;

    /**
     * 价格组(客户)
     */
    private String priceGrp;

    /**
     * 工厂
     */
    private String plant;

    /**
     * 装运点/接收点
     */
    private String shipPoint;

    /**
     * 国际贸易条款 (部分1)
     */
    private String incoterms1;

    /**
     * 借贷项sap凭证号
     */
    private String yhsoVbeln;

    /**
     * 推送SAP的唯一标识
     */
    private String yhsoIntId;

    /**
     * 推送SAP的借贷项行项目编码6位
     */
    private String yhsoItmNumber;

    /**
     * 借贷项sap处理消息
     */
    private String yhsoMessage;

    /**
     * sap入账日期
     */
    private Date vbelnDate;

    /**
     * 开票凭证
     */
    private String vf01Invoice;

    /**
     * 消息类型:;s 成功,e 错误,w 警告,i 信息,a 中断
     */
    private String vf01InvoiceStatus;

    /**
     * 消息文本
     */
    private String vf01InvoiceMsg;

    /**
     * vf01记账日期
     */
    private Date budat;

    /**
     * 推送借贷项标识，0-未推送，1-已推送
     */
    private Integer yhsoFlag;

    /**
     * 推送创建发票标识，0-未推送，1-已推送
     */
    private Integer yhinvoiceFlag;

    /**
     * 回写对账平台标识，0-未推送，1-已推送
     */
    private Integer writeBackFlag;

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

    /**
     * 厂编类型：01-正常厂编；02-贸易厂编
     */
    private String csType;


}