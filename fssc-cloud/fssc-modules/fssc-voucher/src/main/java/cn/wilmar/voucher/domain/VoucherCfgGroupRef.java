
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
import java.util.List;

/**
 * 凭证映射配置表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证映射配置")
@TableName(value = "voucher_cfg_group_ref")
@Data
public class VoucherCfgGroupRef extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 分组ID
     */
    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    /**
     * 映射配置表名称
     */
    @ApiModelProperty(value = "映射配置表名称")
    private String refName;

    /**
     * 是否启用条件(0:否，1:是)
     */
    @ApiModelProperty(value = "是否启用条件(0:否，1:是)")
    private Integer conditionEnabled;

    /**
     * 是否启用优先级(0:否，1:是)
     */
    @ApiModelProperty(value = "是否启用优先级(0:否，1:是)")
    private Integer priorityEnabled;

    /**
     * 映射配置表头
     */
    @ApiModelProperty(value = "映射配置表头")
    @TableField(exist = false)
    private VoucherCfgRefHeader voucherCfgRefHeader;

    /**
     * 映射配置表内容
     */
    @ApiModelProperty(value = "映射配置表内容")
    @TableField(exist = false)
    private List<VoucherCfgRefContent> voucherCfgRefContentList;
}