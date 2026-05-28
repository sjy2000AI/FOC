package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: Acrc客户信贷范围账期控制类型变更类
 * @Author: xinpu
 * @Date: 2024-06-28 11:14
 * @Version: v1.0
 **/
@ApiModel(value = "AcrcCustomerAvCreditDto", description = "Acrc客户信贷范围账期控制类型变更类")
@Data
public class AcrcCustomerAvCreditDto extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "销售组织编码")
    private String vkorg;

    @ApiModelProperty(value = "客户号")
    private String kunnr;

    @ApiModelProperty(value = "业务线")
    private String yline;

    @ApiModelProperty(value = "信贷控制范围")
    private String kkber;

    @ApiModelProperty(value = "AV单账期控制")
    private String zqctrl;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}