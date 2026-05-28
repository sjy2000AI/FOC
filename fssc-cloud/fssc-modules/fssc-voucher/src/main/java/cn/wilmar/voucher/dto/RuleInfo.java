package cn.wilmar.voucher.dto;

import lombok.Data;

/**
 * 条件
 */
@Data
public class RuleInfo {
    /**
     * 规则内容
     */
    private String content;
    /**
     * 规则内容中文
     */
    private String name;
}
