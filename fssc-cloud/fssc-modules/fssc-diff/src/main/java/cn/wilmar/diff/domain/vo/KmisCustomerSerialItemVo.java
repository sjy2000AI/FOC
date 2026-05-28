package cn.wilmar.diff.domain.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: KMIS厂编行项目数据
 * @Author: xinpu
 * @Date: 2024-01-26 14:53
 * @Version: v1.0
 **/
@ApiModel(value = "KmisCustomerSerialItemVo", description = "KMIS厂编行项目数据")
@Data
public class KmisCustomerSerialItemVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "KMIS单据号", required = true)
    private String billId;

    @ApiModelProperty(value = "KMIS系统项目ID", required = true)
    private String number;

    @ApiModelProperty(value = "产品组", required = true)
    private String division;

    @ApiModelProperty(value = "售达方", required = true)
    private String soldToParty;

    @ApiModelProperty(value = "KMIS厂商编码", required = true)
    private String kmisCustomerCode;

    @ApiModelProperty(value = "厂商编码类型", required = true)
    private String customerCodeType;

    @ApiModelProperty(value = "厂商编码", required = true)
    private String customerCode;

    @ApiModelProperty(value = "厂商编码描述", required = true)
    private String customerCodeDes;

    @ApiModelProperty(value = "类型：01-新增客户厂编  02-调整客户厂编编码或启用被禁用的厂编编码  03-禁用厂编编码", required = true)
    private String codeStatus;

    @ApiModelProperty(value = "赊销期限")
    private String creditTerm;

    @ApiModelProperty(value = "合同账期选项")
    private String paymentOption;

    @ApiModelProperty(value = "合同账期天数")
    private String paymentDays;

    @ApiModelProperty(value = "运输在途时间")
    private String transitTime;

    @ApiModelProperty(value = "客户确认收货回执时间")
    private String receiptTime;

    @ApiModelProperty(value = "开票路途时间")
    private String invoiceTime;

    @ApiModelProperty(value = "客户收到票处理时间")
    private String invoiceProcessTime;

    @ApiModelProperty(value = "创建人")
    private String createUser;

    @ApiModelProperty(value = "创建日期")
    private String createDate;

    @ApiModelProperty(value = "创建时间")
    private String createTime;
}
