package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 询证函行项目信息
 * @TableName acrc_form_confirmation_item
 */
@TableName(value ="acrc_form_confirmation_item")
@ApiModel(value = "询证函行项目明细信息", description = "询证函行项目明细信息")
@Data
public class AcrcFormConfirmationItem implements Serializable {
    /**
     * id
     */
    @ApiModelProperty(value = "id", notes = "id")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    private String businessId;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码", notes = "公司代码")
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称", notes = "公司名称")
    private String butxt;

    /**
     * 类型
     */
    @ApiModelProperty(value = "类型", notes = "类型")
    private String typeText;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码", notes = "客户代码")
    private String kunnr;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称", notes = "客户名称")
    private String name1;

    /**
     * 送达方
     */
    @ApiModelProperty(value = "送达方", notes = "送达方")
    private String sendTo;

    /**
     * 送达方名称
     */
    @ApiModelProperty(value = "送达方名称", notes = "送达方名称")
    private String sendToTxt;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围", notes = "信贷范围")
    private String kkber;

    /**
     * 收付条件
     */
    @ApiModelProperty(value = "收付条件", notes = "收付条件")
    private String zterm;

    /**
     * 记账日期
     */
    @ApiModelProperty(value = "记账日期", notes = "记账日期")
    private String budat;

    /**
     * 客户订单号
     */
    @ApiModelProperty(value = "客户订单号", notes = "客户订单号")
    private String bstnk;

    /**
     * 客户验收单号
     */
    @ApiModelProperty(value = "客户验收单号", notes = "客户验收单号")
    private String bolnr;

    /**
     * 行项目客户验收单号
     */
    @ApiModelProperty(value = "行项目客户验收单号", notes = "行项目客户验收单号")
    private String ysdh;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号", notes = "订单号")
    private String vbeln;

    /**
     * 提单号
     */
    @ApiModelProperty(value = "提单号", notes = "提单号")
    private String dvbeln;

    /**
     * 理货日期
     */
    @ApiModelProperty(value = "理货日期", notes = "理货日期")
    private String wadatIst;

    /**
     * 车号
     */
    @ApiModelProperty(value = "车号", notes = "车号")
    private String traid;

    /**
     * 订单原因
     */
    @ApiModelProperty(value = "订单原因", notes = "订单原因")
    private String bezei;

    /**
     * 物料(摘要)
     */
    @ApiModelProperty(value = "物料(摘要)", notes = "物料(摘要)")
    private String arktx;

    /**
     * 物料号
     */
    @ApiModelProperty(value = "物料号", notes = "物料号")
    private String matnr;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述", notes = "物料描述")
    private String atktx1;

    /**
     * 数量
     */
    @ApiModelProperty(value = "数量", notes = "数量")
    private BigDecimal lfimg;

    /**
     * 单位
     */
    @ApiModelProperty(value = "单位", notes = "单位")
    private String vrkme;

    /**
     * 单价
     */
    @ApiModelProperty(value = "单价", notes = "单价")
    private String dj;

    /**
     * 发生额
     */
    @ApiModelProperty(value = "发生额", notes = "发生额")
    private String fse;

    /**
     * 货币
     */
    @ApiModelProperty(value = "货币", notes = "货币")
    private String waers;

    /**
     * 系统发票号
     */
    @ApiModelProperty(value = "系统发票号", notes = "系统发票号")
    private String belnr;

    /**
     * 清账凭证号
     */
    @ApiModelProperty(value = "清账凭证号", notes = "清账凭证号")
    private String augbl;

    /**
     * 金税日期
     */
    @ApiModelProperty(value = "金税日期", notes = "金税日期")
    private String zvatdate;

    /**
     * 金税号
     */
    @ApiModelProperty(value = "金税号", notes = "金税号")
    private String vatnum;

    /**
     * 返利单价
     */
    @ApiModelProperty(value = "返利单价", notes = "返利单价")
    private String fldj;

    /**
     * 返利总额
     */
    @ApiModelProperty(value = "返利总额", notes = "返利总额")
    private String flze;

    /**
     * 金税备注
     */
    @ApiModelProperty(value = "金税备注", notes = "金税备注")
    private String z003;

    /**
     * 虚拟销售组织(美菜专用)
     */
    @ApiModelProperty(value = "虚拟销售组织(美菜专用)", notes = "虚拟销售组织(美菜专用)")
    private String xkorg;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", notes = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", notes = "创建时间")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人", notes = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", notes = "更新时间")
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}