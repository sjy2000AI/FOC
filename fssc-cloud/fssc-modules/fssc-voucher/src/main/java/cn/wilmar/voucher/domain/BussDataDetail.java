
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
 * 业务数据详细信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("buss_data_detail")
@ApiModel(value = "业务数据详细信息")
public class BussDataDetail extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 业务数据基本信息id
     */
    @TableId(type = IdType.NONE)
    @ApiModelProperty(value = "业务数据基本信息id")
    @TableField("base_id")
    private Long baseId;

    /**
     * 业务数据详细信息json
     */
    @ApiModelProperty(value = "业务数据详细信息json")
    @TableField("content")
    private String content;
}