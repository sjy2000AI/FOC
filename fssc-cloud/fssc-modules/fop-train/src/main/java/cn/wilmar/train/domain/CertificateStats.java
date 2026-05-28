package cn.wilmar.train.domain;

import lombok.Data;

/**
 * 岗位资质统计（用于页面数字卡片）
 */
@Data
public class CertificateStats {
    /** 有效证书总数（effective_left >= 0） */
    private Long validCertCount;

    /** 在岗人数（有效证书数据里 user_name 去重） */
    private Long onJobPeopleCount;

    /** 即将到期证书数（0 <= effective_left < 90） */
    private Long expiringCertCount;

    /** 失效证书数（effective_left < 0） */
    private Long expiredCertCount;

    /** 失效人数（失效证书数据里 user_name 去重） */
    private Long expiredPeopleCount;
}

