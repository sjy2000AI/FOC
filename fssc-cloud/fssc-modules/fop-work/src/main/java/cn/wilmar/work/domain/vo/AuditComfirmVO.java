package cn.wilmar.work.domain.vo;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description: 通知审核的VO
 * @date 2024/4/28 15:53
 */
@Data
public class AuditComfirmVO {
    // 来源
    private String source;

    // 单据号
    private String documentNumber;
}
