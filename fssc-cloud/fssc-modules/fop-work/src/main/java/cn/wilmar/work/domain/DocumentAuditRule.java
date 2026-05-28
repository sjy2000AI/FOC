package cn.wilmar.work.domain;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/2/23 13:49
 */
@Data
public class DocumentAuditRule {
    /**
     * 校验点名称
     */
    private String ruleName;

    /**
     * 校验点名称
     */
    private String ruleNameNoScene;

    /**
     * 项目
     */
    private String describe;

    /**
     * 真-校验点
     */
    private String contrast;

    /**
     * 排序key
     */
    private String sortKey;


    public DocumentAuditRule() {
    }

    public DocumentAuditRule(String ruleName, String ruleNameNoScene, String describe, String contrast, String sortKey) {
        this.ruleName = ruleName;
        this.ruleNameNoScene = ruleNameNoScene;
        this.describe = describe;
        this.contrast = contrast;
        this.sortKey = sortKey;
    }
}
