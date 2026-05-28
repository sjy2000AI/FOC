package cn.wilmar.voucher.dto;

import lombok.Data;

/**
 * 代码取值信息
 */
@Data
public class ScriptInfo {
    /**
     * 脚本名称
     */
    private String codeName;
    /**
     * 脚本内容
     */
    private String codeContent;
}
