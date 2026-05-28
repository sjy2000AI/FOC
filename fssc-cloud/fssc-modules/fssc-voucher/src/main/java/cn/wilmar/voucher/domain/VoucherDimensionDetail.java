
package cn.wilmar.voucher.domain;

import cn.wilmar.voucher.dto.VoucherDimensionDetailInfo;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证维度明细表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证维度明细")
@TableName(value = "voucher_dimension_detail")
@Data
public class VoucherDimensionDetail extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 维度ID
     */
    @Excel(name = "维度ID", sort = 1)
    @ApiModelProperty(value = "维度ID")
    private Long dimensionId;

    /**
     * 编码
     */
    @Excel(name = "编码", sort = 2)
    @ApiModelProperty(value = "编码")
    private String code;

    /**
     * 名称
     */
    @Excel(name = "名称", sort = 3)
    @ApiModelProperty(value = "名称")
    private String name;

    /**
     * 是否启用(0:否，1:是)
     */
    @Excel(name = "是否启用", readConverterExp = "0=否,1=是", sort = 4)
    @ApiModelProperty(value = "是否启用(0:否，1:是)")
    private Integer enabled;

    /**
     * 核算系统
     */
    @Excel(name = "核算系统", sort = 5)
    @ApiModelProperty(value = "核算系统")
    private String accountingSys;

    /**
     * 属性值json
     */
    @ApiModelProperty(value = "属性值json")
    private String attrValue;

    /**
     * 上级ID
     */
    //@Excel(name = "上级ID", sort = 6)
    @ApiModelProperty(value = "上级ID")
    private Long parentId;

    /**
     * 上级CODE
     */
    @Excel(name = "上级CODE", sort = 6)
    @ApiModelProperty(value = "上级CODE")
    @TableField(exist = false)
    private String parentCode;

    /**
     * 凭证维度明细信息
     */
    @ApiModelProperty(value = "凭证维度明细信息")
    @TableField(exist = false)
    private List<VoucherDimensionDetailInfo> voucherDimensionDetailInfoList;

    /**
     * 子级凭证维度明细信息
     */
    @ApiModelProperty(value = "子级凭证维度明细信息")
    @TableField(exist = false)
    private List<VoucherDimensionDetail> children;
}