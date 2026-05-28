package com.ruoyi.system.api.domain;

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
 * 客户银行视图
 *
 * @TableName mdm_customer_bank
 */
@ApiModel(value = "客户银行视图")
@TableName(value = "mdm_customer_bank")
@Data
public class MdmCustomerBank extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 签名值
     */
    @ApiModelProperty(value = "签名值")
    private String signature;
    /**
     * 自然空标签
     */
    @ApiModelProperty(value = "自然空标签")
    private String flag;
    /**
     * 自然空时间戳
     */
    @ApiModelProperty(value = "自然空时间戳")
    private String time;
    /**
     * 自然空加密字段
     */
    @ApiModelProperty(value = "自然空加密字段")
    private String secret;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
