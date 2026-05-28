package cn.wilmar.acrc.enums;

import lombok.Getter;

/**
 * @Description: 价差流程批量更新自动枚举类
 * @Author: xinpu
 * @Date: 2024-11-04 14:28
 * @Version: v1.0
 **/
@Getter
public enum DiffSpreadProcBatchUpdateFieldEnum {
    DIFF_REASON("diffReason"),
    BUSI_REASON("busiReason"),
    BUSI_REASON_TXT("busiReasonTxt"),
    ORDER_REASON("orderReason"),
    ORDER_REASON_TXT("orderReasonTxt"),
    BEARER("bearer");

    private final String fieldName;

    DiffSpreadProcBatchUpdateFieldEnum(String fieldName) {
        this.fieldName = fieldName;
    }

    public static DiffSpreadProcBatchUpdateFieldEnum fromString(String fieldName) {
        for (DiffSpreadProcBatchUpdateFieldEnum field : values()) {
            if (field.getFieldName().equals(fieldName)) {
                return field;
            }
        }
        return null;
    }
}