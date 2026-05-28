package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 利润目标达成-目标上传全局开关（按入口，控制全体用户是否可填写目标列）
 *
 * @TableName upload_target_switch
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "目标上传全局开关")
@TableName(value = "upload_target_switch")
@Data
public class UploadTargetSwitch extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("上传入口枚举值（如 ENTERPRISE_BUDGET、ENTERPRISE_CAPACITY）")
    private String entryType;

    @ApiModelProperty("是否允许上传目标列：true-允许，false-禁止")
    private Boolean enabled;

    @ApiModelProperty("备注")
    private String remark;
}
