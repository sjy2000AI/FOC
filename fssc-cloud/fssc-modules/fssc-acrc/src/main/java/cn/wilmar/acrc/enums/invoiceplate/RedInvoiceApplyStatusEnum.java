package cn.wilmar.acrc.enums.invoiceplate;

/**
 * @Description: 红字确认单申请的申请状态
 * @Author: xinpu
 * @Date: 2025-12-18 15:15
 * @Version: v1.0
 **/
public enum RedInvoiceApplyStatusEnum {
    /**
     * 01-无需确认 02-销方录入待购方确认 03-购方录入待销方确认 04-购销双方已确认 05-作废（销方录入购方否认） 06-作废（购方录入销方否认） 
     * 07-作废（超72小时未确认） 08-作废（发起方已撤销） 09-作废（确认后撤销） 10-作废（异常凭证）
     */
    NO_CONFIRM("01", "无需确认"),
    SELLER_INPUT_WAIT_BUYER_CONFIRM("02", "销方录入待购方确认"),
    BUYER_INPUT_WAIT_SELLER_CONFIRM("03", "购方录入待销方确认"),
    BOTH_CONFIRMED("04", "购销双方已确认"),
    CANCELLED_BY_BUYER_DENY("05", "作废（销方录入购方否认）"),
    CANCELLED_BY_SELLER_DENY("06", "作废（购方录入销方否认）"),
    CANCELLED_TIMEOUT("07", "作废（超72小时未确认）"),
    CANCELLED_INITIATOR_WITHDRAW("08", "作废（发起方已撤销）"),
    CANCELLED_AFTER_CONFIRM("09", "作废（确认后撤销）"),
    CANCELLED_ABNORMAL("10", "作废（异常凭证）");

    private final String code;
    private final String description;
    
    RedInvoiceApplyStatusEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static RedInvoiceApplyStatusEnum getByCode(String code) {
        for (RedInvoiceApplyStatusEnum value : RedInvoiceApplyStatusEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}