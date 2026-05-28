package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: MdmVatInvoiceSummary
 * @Description: SAP金税发票VAT汇总信息(vatSummary) - ZSGFI010
 * @TableName mdm_vat_invoice_summary
 */
@ApiModel(value = "SAP金税发票VAT汇总信息", description = "金税发票VAT汇总信息 ZSGFI010")
@TableName(value = "mdm_vat_invoice_summary")
@Data
public class MdmVatInvoiceSummary implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的主行项目vatnum
     */
    @ApiModelProperty(value = "关联金税发票号")
    private String vatnum;

    /**
     * 关联的主行项目zposnr
     */
    @ApiModelProperty(value = "关联金税发票行项目")
    private String zposnr;

    /**
     * 公司 BUKRS
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    /**
     * 数量 AMOUNT
     */
    @ApiModelProperty(value = "数量/金额")
    private String amount;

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

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
