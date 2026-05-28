
package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 凭证模板字段库
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证模板字段库")
@TableName(value = "voucher_template_field_set")
@Data
public class VoucherTemplateFieldSet extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 字段ID
     */
    @ApiModelProperty(value = "字段ID")
    private String fieldId;

    /**
     * 字段名称
     */
    @ApiModelProperty(value = "字段名称")
    private String fieldName;

    /**
     * 字段长度
     */
    @ApiModelProperty(value = "字段长度")
    private Integer fieldDataLength;

    /**
     * 字段控件类型
     */
    @ApiModelProperty(value = "字段控件类型")
    private String fieldUiType;

    /**
     * 字段来源
     */
    @ApiModelProperty(value = "字段来源")
    private String fieldDataSource;

    /**
     * 字段来源类型(0-维度数据,1-主数据)
     */
    @ApiModelProperty(value = "字段来源类型(0-维度数据,1-主数据)")
    private String fieldDataSourceType;

    /**
     * 字段位置(1:凭证抬头；2:凭证行项目)
     */
    @ApiModelProperty(value = "字段位置(1:凭证抬头；2:凭证行项目)")
    private Integer fieldPosition;

    /**
     * sap字段
     */
    @ApiModelProperty(value = "sap字段")
    private String sapFieldId;

    /**
     * sap字段长度
     */
    @ApiModelProperty(value = "sap字段长度")
    private Integer sapFieldLength;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}