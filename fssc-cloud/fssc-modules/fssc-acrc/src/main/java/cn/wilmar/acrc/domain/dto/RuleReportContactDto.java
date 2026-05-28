package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 客户结算规则报表-联系人数据
 * @Author: xinpu
 * @Date: 2024-08-06 20:28
 * @Version: v1.0
 **/
@ApiModel(value = "RuleReportContactDto", description = "客户结算规则报表-联系人数据")
@Data
public class RuleReportContactDto {
    @ApiModelProperty(value = "唯一key", notes = "业务单号+数据库id+联系人类型编码")
    @ExcelIgnore
    private String ruleFormId;

    @ApiModelProperty(value = "业务单号")
    @ExcelIgnore
    private String businessId;

    //配置维度
    @ApiModelProperty(value = "销售组织", notes = "编码-描述")
    @ExcelProperty(value = "销售组织*")
    private String salesOrg;

    @ApiModelProperty(value = "事业部", notes = "编码-描述")
    @ExcelProperty(value = "事业部*")
    private String bu;

    @ApiModelProperty(value = "客户", notes = "编码-描述")
    @ExcelProperty(value = "客户*")
    private String customer;

    //基本信息
    @ApiModelProperty(value = "所属集团")
    @ExcelProperty(value = "所属集团*")
    private String grpDesc;

    @ApiModelProperty(value = "标准系统", notes = "编码-描述")
    @ExcelProperty(value = "标准系统*")
    private String sysCode;

    //联系人信息
    @ApiModelProperty(value = "业务员姓名", notes = "contacts_type=1表示业务员")
    @ExcelProperty(value = "业务员姓名")
    private String salesManName;

    @ApiModelProperty(value = "业务员电话")
    @ExcelProperty(value = "业务员电话")
    private String salesManPhone;

    @ApiModelProperty(value = "客户联系人姓名", notes = "contacts_type=2表示客户联系人")
    @ExcelProperty(value = "客户联系人姓名")
    private String contactsName;

    @ApiModelProperty(value = "客户联系人电话")
    @ExcelProperty(value = "客户联系人电话")
    private String contactsPhone;

    @ApiModelProperty(value = "客户联系人邮箱")
    @ExcelProperty(value = "客户联系人邮箱")
    private String contactsEmail;

    @ApiModelProperty(value = "接收税票/接收询证", notes = "客户联系人才有该属性，二选一，编码转描述")
    @ExcelProperty(value = "接收税票/接收询证")
    private String taxOrInquirer;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    @ExcelIgnore
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @ExcelIgnore
    private String orderChannelTxt;
}
