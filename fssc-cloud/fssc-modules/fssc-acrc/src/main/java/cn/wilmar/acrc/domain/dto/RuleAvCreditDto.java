package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 对账规则账期控制类型实体类
 * @Author: xinpu
 * @Date: 2024-06-26 16:36
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "RuleAvCreditDto", description = "信贷范围账期控制类型发生变更校验类")
public class RuleAvCreditDto {
    @ApiModelProperty(value = "智能对账系统配置清账规则信息表的主键")
    private Long id;
    @ApiModelProperty(value = "单据号")
    private String businessId;
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    @ApiModelProperty(value = "销售组织编码")
    private String salesOrg;
    @ApiModelProperty(value = "客户代码")
    private String customer;
    @ApiModelProperty(value = "事业部")
    private String bu;
    @ApiModelProperty(value = "状态，A-激活，C-待处理，D-已删除，M-主数据标记删除")
    private String ruleStatus;
    @ApiModelProperty(value = "信贷范围")
    private String kkber;
    @ApiModelProperty(value = "账期控制类型")
    private String avCredit;
    @ApiModelProperty(value = "清账方式")
    private String cam;
    @ApiModelProperty(value = "回款明细信息来源")
    private String inforSources;
}