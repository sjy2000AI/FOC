package com.ruoyi.system.api.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 客户银行视图
 *
 * @TableName mdm_customer_bank
 */
@ApiModel(value = "客户银行视图")
@Data
public class MdmCustomerBankVO implements Serializable {

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;

    /**
     * 银行国家代码
     */
    @ApiModelProperty(value = "银行国家代码")
    private String banks;

    /**
     * 银行代码
     */
    @ApiModelProperty(value = "银行代码")
    private String bankl;

    /**
     * 完整银行帐户号码
     */
    @ApiModelProperty(value = "完整银行帐户号码")
    @JsonProperty(value = "bankn_ALL")
    private String banknAll;

    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称")
    private String banka;

    /**
     * 帐户持有人姓名
     */
    @ApiModelProperty(value = "帐户持有人姓名")
    private String koinh;

    /**
     * 对方开户行类型
     */
    @ApiModelProperty(value = "对方开户行类型")
    private String bvtyp;

    /**
     * 分行
     */
    @ApiModelProperty(value = "分行")
    private String brnch;

    /**
     * 开票银行标识
     */
    @ApiModelProperty(value = "开票银行标识")
    private String zzkpyhbs;

    /**
     * 付款银行标识
     */
    @ApiModelProperty(value = "付款银行标识")
    private String zzfkyhbs;

    /**
     * 收款银行标识
     */
    @ApiModelProperty(value = "收款银行标识")
    private String zzskyhbs;

    /**
     * 签名视图1
     */
    private List<SignatureInfo> bankSign1;
    /**
     * 签名视图2
     */
    private List<SignatureInfo> bankSign2;
    /**
     * 签名视图3
     */
    private List<SignatureInfo> bankSign3;
    /**
     * 签名视图4
     */
    private List<SignatureInfo> bankSign4;
    /**
     * 签名视图5
     */
    private List<SignatureInfo> bankSign5;
    /**
     * 异常签名标识
     */
    private List<ExceptionSignInfo> exceptionSign;

    @Serial
    private static final long serialVersionUID = 1L;
}
