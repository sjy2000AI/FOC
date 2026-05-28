package cn.wilmar.invoice.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 销项统一规则明细
 */
@Data
public class InvoiceRuleItemRes implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    private Long id;

    /**
     * 规则名称
     */
    private String configName;

    /**
     * 创建方，AR-销方，AP-购方
     */
    private String accountType;

    /**
     * 业务单分类
     */
    private String customerBizOrderCategory;

    /**
     * 销方生效范围类型，0-集团/所有，1-公司
     */
    private Integer sellerEffectType;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 销方税号
     */
    private String sellerTaxNo;

    /**
     * 购方生效范围类型，0-集团/所有，1-公司
     */
    private Integer buyerEffectType;

    /**
     * 购方名称
     */
    private String buyerName;

    /**
     * 购方税号
     */
    private String buyerTaxNo;

    /**
     * 业务单扩展属性匹配项
     */
    private List<InvoiceRuleAttributeRes> attributeList;
}