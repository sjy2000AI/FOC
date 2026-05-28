package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 对账平台基本配置表
 * @Author: xinpu
 * @Date: 2024-09-09 16:50
 * @Version: v1.0
 **/
@ApiModel(value = "CfgAccountBasic", description = "对账平台基本配置表")
@TableName(value = "cfg_account_basic")
@Data
public class CfgAccountBasic extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 配置类型
     */
    @ApiModelProperty(value = "配置类型")
    private String cfgType;

    /**
     * 配置类型描述
     */
    @ApiModelProperty(value = "配置类型描述")
    private String cfgTypeTxt;

    /**
     * 配置值
     */
    @ApiModelProperty(value = "配置值")
    private String cfgValue;

    /**
     * 配置值描述
     */
    @ApiModelProperty(value = "配置值描述")
    private String cfgValueTxt;
}