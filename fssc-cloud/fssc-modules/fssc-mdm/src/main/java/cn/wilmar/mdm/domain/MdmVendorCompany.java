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
@ApiModel(value = "供应商公司信息")
@TableName(value = "mdm_vendor_company")
@Data
public class MdmVendorCompany extends BaseEntity implements Serializable {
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
     * 记录创建日期 (erdat)
     */
    private String createdDate;

    /**
     * 创建对象的人员名称 (ernam)
     */
    private String createdBy;

    /**
     * 对公司代码过帐冻结 (sperr)
     */
    private String accountingBlocked;

    /**
     * 主记录删除标记(公司代码级) (loevm)
     */
    private String deletionFlag;

    /**
     * 总帐中的统驭科目 (akont)
     */
    private String reconciliationAccount;

    /**
     * 人员编号（员工供应商HR的编号） (pernr)
     */
    private String personnelNumber;

    /**
     * 根据分配号排序代码 (zuawa)
     */
    private String sortingKey;

    /**
     * 付款条件代码 (zterm)
     */
    private String paymentTermsCode;

    /**
     * 检查双重发票或信贷凭单的标志 (reprf)
     */
    private String doubleInvoiceCheckFlag;

    /**
     * 公司代码 (bukrs)
     */
    private String companyCode;

    /**
     * 主记录的删除冻结（公司代码级） (nodel)
     */
    private String deletionBlocked;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    private Integer delFlag;
}
