package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: MdmVatInvoiceSubItem
 * @Description: SAP金税发票VAT子行项目(vatSubItem) - ZSGFI005
 * @TableName mdm_vat_invoice_sub_item
 */
@ApiModel(value = "SAP金税发票VAT子行项目", description = "金税发票VAT子行项目信息 ZSGFI005")
@TableName(value = "mdm_vat_invoice_sub_item")
@Data
public class MdmVatInvoiceSubItem implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的主行项目vatnum（非数据库外键，冗余存储）
     */
    @ApiModelProperty(value = "关联金税发票号")
    private String vatnum;

    /**
     * 关联的主行项目zposnr
     */
    @ApiModelProperty(value = "关联金税发票行项目")
    private String zposnr;

    /**
     * 益海金税发票批号 ZNO2
     */
    @ApiModelProperty(value = "益海金税发票批号")
    private String zno2;

    /**
     * 是否存在PDF文件 ZEVAT_TSZT  'X'存在，''不存在
     */
    @ApiModelProperty(value = "是否存在PDF文件 X:存在")
    @JsonProperty("zevat_TSZT")
    @Alias("zevat_TSZT")
    private String zevatTszt;

    /**
     * 结算单号 DOC_NO
     */
    @ApiModelProperty(value = "结算单号")
    @JsonProperty("doc_NO")
    @Alias("doc_NO")
    private String docNo;

    /**
     * 目标系统ID TARGET_SYS_ID
     */
    @ApiModelProperty(value = "目标系统ID")
    @JsonProperty("target_SYS_ID")
    @Alias("target_SYS_ID")
    private String targetSysId;

    /**
     * 销售组织 VKORG
     */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    /**
     * 公司代码 BUKRS
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    /**
     * 财务凭证 BELNR
     */
    @ApiModelProperty(value = "财务凭证")
    private String belnr;

    /**
     * 年度 GJAHR
     */
    @ApiModelProperty(value = "年度")
    private String gjahr;

    /**
     * 批次号 BATCH_NO
     */
    @ApiModelProperty(value = "批次号")
    @JsonProperty("BATCH_NO")
    @Alias("BATCH_NO")
    private String batchNo;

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
