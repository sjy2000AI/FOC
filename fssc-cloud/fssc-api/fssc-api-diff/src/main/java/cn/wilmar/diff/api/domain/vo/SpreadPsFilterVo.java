package cn.wilmar.diff.api.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 价差流程价差查询类
 * @Author: xinpu
 * @Date: 2024-04-08 11:53
 * @Version: v1.0
 **/
@Data
public class SpreadPsFilterVo implements Serializable {
    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    /** 零售商系统代码：所属系统 */
    @ApiModelProperty(value = "零售商系统代码：所属系统")
    private String kdgrp;

    @ApiModelProperty(value = "客户代码")
    private String cust;

    @ApiModelProperty(value = "物料清单")
    private List<String> mrtlList;
    
    @ApiModelProperty(value = "订单创建日期清单")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private List<Date> salesOrderDateList;
    
    @ApiModelProperty (value = "当前数据的分组号")
    private Integer currGroupNo;
}