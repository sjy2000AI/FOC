package cn.wilmar.mdm.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 利润目标达成上传入口枚举（与线上配置一致）
 */
@Getter
@AllArgsConstructor
public enum UploadEntryEnum {

    /** 利润预算达成-集团财务上传 */
    GROUP_FINANCE("利润预算达成-集团财务上传", "利润预算达成-集团财务上传"),

    /** 利润预算达成-企业上传 */
    ENTERPRISE_BUDGET("利润预算达成-企业上传", "利润预算达成-企业上传"),

    /** 产能利用率-企业上传 */
    ENTERPRISE_CAPACITY("产能利用率-企业上传", "产能利用率");

    /** 入口名称 */
    private final String name;

    /** 对应 Excel Sheet 名称 */
    private final String sheetName;
}
