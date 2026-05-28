package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CustomerKkberDTO
 * @Description: 封装SAP返回的客户信贷范围数据信息
 * @Author: guofeng5
 * @CreateAt: 2024-01-12 9:56
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-12 9:56
 * @Comments: 包含客户的信贷范围，客户属性
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "CustomerKkberDTO", description = "客户信贷范围信息")
public class CustomerKkberDTO {
    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    private String kkber;
    /**
     * 信贷范围描述
     */
    @ApiModelProperty(value = "信贷范围描述")
    private String kkberTxt;
    /**
     * 客户属性
     */
    @ApiModelProperty(value = "账期控制类型")
    private String avCredit;

    /**
     * 客户属性描述
     */
    @ApiModelProperty(value = "账期控制类型描述")
    private String avCreditTxt;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    private String orderChannelTxt;
}
