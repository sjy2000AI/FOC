package com.wilmar.common.esign.constant;

/**
 * @Description: e签宝常量类
 * @Author: zhoum
 * @Date: 2025年4月16日 21:04
 * @Version: v1.0
 **/
public class ESignConstant {

    //证件类型 11-组织机构代码 12-社会信用代码 13-工商注 册代码
    public static final String LICENSE_TYPE_CREDIT = "12";

    /** 文件直传接口 */
    public static final String ESIGN_FILE_UPLOAD_URL = "esign.file.upload.url";

    /** 发起签署流程接口 */
    public static final String ESIGN_CREATE_SIGN_FLOWS_URL = "esign.internal.org.url";

    /** 查询内部机构详情接口 */
    public static final String ESIGN_INTERNAL_ORG_URL = "esign.internal.org.url";

    /** 查询外部机构详情接口 */
    public static final String ESIGN_EXTERNAL_ORG_URL = "esign.external.org.url";

}
