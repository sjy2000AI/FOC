
package cn.wilmar.voucher.domain;

import cn.wilmar.voucher.dto.VoucherCfgRefHeaderInfo;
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
 * 凭证映射配置表头字段表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证映射配置表头字段")
@TableName(value = "voucher_cfg_ref_header")
@Data
public class VoucherCfgRefHeader extends BaseEntity implements Serializable {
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
     * 映射配置表头信息
     */
    @ApiModelProperty(value = "映射配置表头信息")
    private String refHeader;

    /**
     * 映射配置表头信息
     */
    @ApiModelProperty(value = "映射配置表头信息")
    @TableField(exist = false)
    private VoucherCfgRefHeaderInfo voucherCfgRefHeaderInfo;
}