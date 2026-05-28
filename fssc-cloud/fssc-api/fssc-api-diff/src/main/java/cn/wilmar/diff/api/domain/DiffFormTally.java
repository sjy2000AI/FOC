package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 未理货流程行项目数据
 * @Author: xinpu
 * @Date: 2024-01-02 15:02
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormTally", description = "未理货流程行项目数据")
@TableName(value = "diff_form_tally")
@Data
public class DiffFormTally extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号", notes = "业务主键")
    @Excel(name = "业务单号")
    @TableField(fill = FieldFill.INSERT)
    private String businessId;

    @ApiModelProperty(value = "行项目编码", notes = "业务主键")
    @Excel(name = "行项目编码")
    @TableField(fill = FieldFill.INSERT)
    private Integer itemId;

    @ApiModelProperty(value = "对账批次号", required = true)
    @NotBlank(message = "{batchNo}{canNotEmpty}")
    @Excel(name = "对账批次号")
    @TableField(fill = FieldFill.INSERT)
    private String batchNo;

    @ApiModelProperty(value = "对账批次ID", required = true)
    @Positive(message = "{batchId}{mustPositive}")
    @Excel(name = "对账批次ID")
    private Long batchId;

    @ApiModelProperty(value = "系统发票")
    @Excel(name = "系统发票")
    private String sysInvoice;

    @ApiModelProperty(value = "发票行项目")
    @Excel(name = "发票行项目")
    private String invoiceItem;

    @ApiModelProperty(value = "提单号", required = true)
    @NotBlank(message = "{bolNo}{canNotEmpty}")
    @Excel(name = "提单号")
    @TableField(fill = FieldFill.INSERT)
    private String bolNo;

    @ApiModelProperty(value = "提单行项目号", required = true)
    @NotBlank(message = "{bolNoItem}{canNotEmpty}")
    @Excel(name = "提单行项目号")
    @TableField(fill = FieldFill.INSERT)
    private String bolNoItem;

    @ApiModelProperty(value = "验收数量", notes = "用户可修改")
    @Excel(name = "验收数量")
    private BigDecimal quantity;

    @ApiModelProperty(value = "销售数量")
    @Excel(name = "销售数量")
    private BigDecimal salesAmt;

    @ApiModelProperty(value = "销售单位")
    @TableField(fill = FieldFill.INSERT)
    @Excel(name = "销售单位")
    private String salesUnit;

    @ApiModelProperty(value = "客户采购订单号")
    @Excel(name = "客户采购订单号")
    private String poNo;

    @ApiModelProperty(value = "客户新采购订单号")
    @Excel(name = "客户新采购订单号")
    private String newPoNo;

    @ApiModelProperty(value = "物料")
    @Excel(name = "物料")
    private String mrtl;

    @ApiModelProperty(value = "业物料描述")
    @Excel(name = "业物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "pgi日期")
    @Excel(name = "pgi日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date pgiDate;

    @ApiModelProperty(value = "zdf日期")
    @Excel(name = "zdf日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date zdfDate;

    @ApiModelProperty(value = "装运点")
    @Excel(name = "装运点")
    private String shippingPoint;

    @ApiModelProperty(value = "装运点描述")
    @Excel(name = "装运点描述")
    private String shippingPointTxt;

    @ApiModelProperty(value = "理货工厂")
    @Excel(name = "理货工厂")
    private String tallyPlant;

    @ApiModelProperty(value = "理货工厂描述")
    @Excel(name = "理货工厂描述")
    private String tallyPlantTxt;

    @ApiModelProperty(value = "理货状态")
    @Excel(name = "理货状态")
    private String tallyStatus;

    @ApiModelProperty(value = "理货标识", notes = "0-未理货，1-理货")
    @Excel(name = "理货标识（0-未理货，1-理货）")
    private Integer tallyMark;

    @ApiModelProperty(value = "理货人", notes = "域账号")
    @Excel(name = "理货人")
    private String tallyEmpld;

    @ApiModelProperty(value = "理货人姓名")
    @Excel(name = "理货人姓名")
    private String tallyEmpname;

    @ApiModelProperty(value = "理货时间")
    @Excel(name = "理货时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date tallyTime;

    @ApiModelProperty(value = "sap返回理货消息")
    @Excel(name = "sap返回理货消息")
    private String sapMsg;

    @ApiModelProperty(value = "上一次操作消息")
    @Excel(name = "上一次操作消息")
    private String handleMsg;

    @ApiModelProperty(value = "是否可修改验收数量")
    @TableField(exist = false)
    private boolean disabledQuantity;
}