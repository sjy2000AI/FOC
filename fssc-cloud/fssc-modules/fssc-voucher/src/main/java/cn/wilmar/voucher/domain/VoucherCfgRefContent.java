
package cn.wilmar.voucher.domain;

import cn.wilmar.voucher.dto.VoucherCfgRefContentInfo;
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
 * 凭证映射配置内容表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证映射配置内容")
@TableName(value = "voucher_cfg_ref_content")
@Data
public class VoucherCfgRefContent extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 映射配置表ID
     */
    @ApiModelProperty(value = "映射配置表ID")
    private Long refId;

    /**
     * 映射配置内容
     */
    @ApiModelProperty(value = "映射配置内容")
    private String refContent;


    /**
     * 映射配置内容信息
     */
    @ApiModelProperty(value = "映射配置内容信息")
    @TableField(exist = false)
    private VoucherCfgRefContentInfo voucherCfgRefContentInfo;
}