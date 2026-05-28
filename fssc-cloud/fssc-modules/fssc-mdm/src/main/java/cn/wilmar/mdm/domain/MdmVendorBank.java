package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "供应商银行信息")
@TableName(value = "mdm_vendor_bank")
@Data
public class MdmVendorBank extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 供应商代码 (lifnr)
     */
    private String vendorCode;

    /**
     * 银行国家代码 (banks)
     */
    private String bankCountryCode;

    /**
     * 银行代码 (bankl)
     */
    private String bankCode;

    /**
     * 银行账户号码BANKN+BKREF (bankn_all)
     */
    private String bankAccountNumberAll;

    /**
     * 对方开户行类型   合作银行类型 (bvtyp)
     */
    private String bankType;

    /**
     * 帐户持有人姓名 (koinh)
     */
    private String accountHolderName;

    /**
     * 银行帐户号码 (bankn)
     */
    private String bankAccountNumber;

    /**
     * 银行帐户的参考规定 (bkref)
     */
    private String bankReference;

    /**
     * 开户行名称 (banka)
     */
    private String bankName;

    /**
     * 分行代码 (brnch)
     */
    private String branchCode;

    /**
     * 城市文本 (ctext)
     */
    private String cityText;

    /**
     * 省份 (prtxt)
     */
    private String provinceText;

    /**
     * 签名(bankSign1...bankSign5拼接)
     */
    private String bankSign;
}
