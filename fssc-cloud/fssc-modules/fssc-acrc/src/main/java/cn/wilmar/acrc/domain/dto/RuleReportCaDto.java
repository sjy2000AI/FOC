package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 客户结算规则报表-清账数据
 * @Author: xinpu
 * @Date: 2024-08-06 20:28
 * @Version: v1.0
 **/
@ApiModel(value = "RuleReportCaDto", description = "客户结算规则报表-清账数据")
@Data
public class RuleReportCaDto {
    @ApiModelProperty(value = "唯一key", notes = "业务单号+数据库id")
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

    @ApiModelProperty(value = "信贷范围")
    @ExcelProperty(value = "信贷范围*")
    private String kkber;

    //清账规则
    @ApiModelProperty(value = "账期控制类型")
    @ExcelProperty(value = "账期控制类型*")
    private String avCredit;

    @ApiModelProperty(value = "回款明细信息来源")
    @ExcelProperty(value = "回款明细信息来源*")
    private String inforSources;

    @ApiModelProperty(value = "清账方式")
    @ExcelProperty(value = "清账方式*")
    private String cam;
    
    @ApiModelProperty(value = "清账附件数量")
    @ExcelProperty(value = "清账附件数量")
    private Integer camAttachmentNum;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    @ExcelIgnore
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @ExcelIgnore
    private String orderChannelTxt;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    @ExcelProperty(value = "录款后等待匹配时长（h）")
    private BigDecimal stacWaitTime;
}
