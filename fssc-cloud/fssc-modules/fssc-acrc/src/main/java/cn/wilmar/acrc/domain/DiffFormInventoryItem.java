package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 盘盈亏流程行项目表
 *
 * @TableName diff_form_inventory_item
 */
@TableName(value = "diff_form_inventory_item")
@ApiModel(value = "盘盈亏流程行项目", description = "盘盈亏流程行项目明细信息")
@Data
public class DiffFormInventoryItem extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "行项目id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "单据号")
    private String businessId;

    @ApiModelProperty(value = "序号")
    @TableField(exist = false)
    @Excel(name = "序号", cellType = Excel.ColumnType.NUMERIC, prompt = "序号")
    private int itemNo;

    @ApiModelProperty(value = "采购订单号")
    @Excel(name = "采购订单号", cellType = Excel.ColumnType.STRING, prompt = "采购订单号")
    private String poNo;

    @ApiModelProperty(value = "物料号")
    @Excel(name = "物料号", cellType = Excel.ColumnType.STRING, prompt = "物料号")
    private String mrtl;

    @ApiModelProperty(value = "物料描述")
    @Excel(name = "物料描述", cellType = Excel.ColumnType.STRING, prompt = "物料描述")
    private String mrtlTxt;

    @NotBlank(message = "{inventory.diffType}{canNotEmpty}")
    @ApiModelProperty(value = "差异类型代码")
    @Excel(name = "差异类型代码", cellType = Excel.ColumnType.STRING, prompt = "差异类型代码")
    private String diffType;

    @ApiModelProperty(value = "差异类型描述")
    @TableField(exist = false)
    @Excel(name = "差异类型描述", cellType = Excel.ColumnType.STRING, prompt = "差异类型描述")
    private String diffTypeTxt;

    @NotNull(message = "{inventory.diffNum}{canNotEmpty}")
    @DecimalMin(value = "0.000000001", message = "{inventory.diffNum}{biggerThanZero}")
    @ApiModelProperty(value = "差异数量")
    @Excel(name = "差异数量", cellType = Excel.ColumnType.NUMERIC, prompt = "差异数量")
    private BigDecimal diffQuan;

    @ApiModelProperty(value = "销售单位")
    @Excel(name = "销售单位", cellType = Excel.ColumnType.STRING, prompt = "销售单位")
    private String salesUnit;

    @ApiModelProperty(value = "原因备注")
    @Excel(name = "原因", cellType = Excel.ColumnType.STRING, prompt = "原因")
    private String causeRemarks;

    @ApiModelProperty(value = "主流程行项目id")
    private Long parentItemId;

    @Valid
    @NotBlank(message = "{inventory.orderReason}{canNotEmpty}")
    @ApiModelProperty(value = "订单原因编码")
    @Excel(name = "订单原因编码", cellType = Excel.ColumnType.STRING, prompt = "订单原因编码")
    private String ocType;

    @ApiModelProperty(value = "订单原因描述")
    @TableField(exist = false)
    @Excel(name = "订单原因描述", cellType = Excel.ColumnType.STRING, prompt = "订单原因描述")
    private String ocTypeTxt;

    @ApiModelProperty(value = "系统发票")
    @Excel(name = "系统发票号", cellType = Excel.ColumnType.STRING, prompt = "系统发票号")
    private String sysInvoice;

    @ApiModelProperty(value = "发票行项目")
    @Excel(name = "发票行项目", cellType = Excel.ColumnType.STRING, prompt = "发票行项目")
    private String invoiceItem;

    @ApiModelProperty(value = "销售订单")
    private String salesOrder;

    @ApiModelProperty(value = "销售订单行项目")
    private String salesOrderItem;

    @ApiModelProperty(value = "提单")
    private String delvNo;

    @ApiModelProperty(value = "提单行项目")
    private String delvNoItem;

    @ApiModelProperty(value = "SAP接口状态")
    private String sapStatus;

    @ApiModelProperty(value = "SAP返回消息")
    @Excel(name = "处理消息", cellType = Excel.ColumnType.STRING, prompt = "处理消息")
    private String sapMsg;

    @ApiModelProperty(value = "SAP返回销售订单")
    @Excel(name = "SAP订单号", cellType = Excel.ColumnType.STRING, prompt = "SAP订单号")
    private String sapSalesOrder;

    @ApiModelProperty(value = "SAP返回提单")
    @Excel(name = "SAP提单号", cellType = Excel.ColumnType.STRING, prompt = "SAP提单号")
    private String sapDelvNo;



    @ApiModelProperty(value = "SAP返回系统发票")
    @Excel(name = "SAP系统发票", cellType = Excel.ColumnType.STRING, prompt = "SAP系统发票")
    private String sapSysInvoice;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    /**
     * 虚拟单号
     */
    @ApiModelProperty(value = "虚拟单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String virtualNo;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}