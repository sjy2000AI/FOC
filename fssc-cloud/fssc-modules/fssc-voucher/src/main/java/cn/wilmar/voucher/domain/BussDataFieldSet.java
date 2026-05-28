
package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 业务数据字段库
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务数据字段")
@TableName(value = "buss_data_field_set")
@Data
public class BussDataFieldSet extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 字段类型
     */
    @ApiModelProperty(value = "字段类型")
    private String fieldType;

    /**
     * 字段位置(head:单据基本信息；payee:收款方信息；expense:费用明细；invoice:发票信息；payment:付款信息)
     */
    @ApiModelProperty(value = "字段位置(head:单据基本信息；payee:收款方信息；expense:费用明细；invoice:发票信息；payment:付款信息)")
    private String fieldPosition;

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
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;
}