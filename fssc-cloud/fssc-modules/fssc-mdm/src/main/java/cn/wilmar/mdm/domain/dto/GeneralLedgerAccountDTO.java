package cn.wilmar.mdm.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 总账科目信息DTO
 *
 * @author
 * @version 1.0
 * @date 2025/9/2 13:28
 */
@Data
public class GeneralLedgerAccountDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     * S: 成功
     * E: 错误
     */
    @JsonProperty("EM_TYPE")
    private String code;

    /**
     * 消息文本
     * 包含具体的错误或成功信息
     */
    @JsonProperty("EM_MSG")
    private String errMsg;

    /**
     * 总账科目信息列表
     */
    @JsonProperty("IT_ACCOUNT")
    private List<AccountItem> accountList;

    /**
     * 总账科目明细项
     */
    @Data
    public static class AccountItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 总账科目编号
         * 唯一标识一个总账科目的代码
         */
        @JsonProperty("SAKNR")
        private String subjectCode;

        /**
         * 公司代码
         * 科目所属的公司实体代码
         */
        @JsonProperty("BUKRS")
        private String companyCode;

        /**
         * 标识：是否为过账而冻结科目？
         * 控制科目是否可以用于过账操作
         */
        @JsonProperty("XSPEBB")
        private String isFreeze;

        /**
         * 标识：科目是否标记为删除？
         * 标记科目是否已被逻辑删除
         */
        @JsonProperty("XLOEB")
        private String isDelete;

        /**
         * 标识：是否为过账而冻结科目？
         * 控制科目是否可以用于过账操作(备用字段)
         */
        @JsonProperty("XSPEBA")
        private String isFreeze2;

        /**
         * 标识：科目是否标记为删除？
         * 标记科目是否已被逻辑删除(备用字段)
         */
        @JsonProperty("XLOEV")
        private String isDelete2;

        /**
         * 文本
         * 科目的描述文本，通常为科目名称
         */
        @JsonProperty("TXT50")
        private String subjectText;

        /**
         * 科目是统驭科目
         * 标识该科目是否为统驭科目(如应收、应付等)
         */
        @JsonProperty("MITKZ")
        private String isTally ;

        /**
         * 货币码
         * 科目使用的货币类型代码
         */
        @JsonProperty("WAERS")
        private String currencyCode;

        /**
         * 标识：仅以本币管理余额
         * 控制科目余额是否仅以本位币进行管理
         */
        @JsonProperty("XSALH")
        private String isOnlyManageCurrency;

        /**
         * 标识：是否只能自动过账到科目？
         * 控制科目是否只允许系统自动过账，禁止手工过账
         */
        @JsonProperty("XINTB")
        private String isAutoPost;
    }
}
