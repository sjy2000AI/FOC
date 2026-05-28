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
import java.math.BigDecimal;

@ApiModel(value = "StacCfgTailDifference",description = "清账流程-客户尾差金额配置信息")
@TableName(value ="stac_cfg_tail_difference")
@Data
public class StacCfgTailDifference extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "客户组3")
    private String kvgr3;

    @ApiModelProperty(value = "客户小类")
    private String zkhxldm;

    @ApiModelProperty(value = "尾差金额")
    private BigDecimal amount;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}