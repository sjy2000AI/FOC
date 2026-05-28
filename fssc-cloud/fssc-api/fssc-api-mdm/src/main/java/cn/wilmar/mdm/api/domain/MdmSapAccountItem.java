package cn.wilmar.mdm.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 总账科目信息对象 mdm_sap_account_item
 *
 * @author
 * @date 2025-09-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mdm_sap_account_item")
public class MdmSapAccountItem extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 总账科目编号
     */
    @TableField("subject_code")
    private String subjectCode;

    /**
     * 公司代码
     */
    @TableField("company_code")
    private String companyCode;

    /**
     * 标识：是否为过账而冻结科目
     */
    @TableField("is_freeze")
    private String isFreeze;

    /**
     * 标识：科目是否标记为删除
     */
    @TableField("is_delete")
    private String isDelete;

    /**
     * 标识：是否为过账而冻结科目
     */
    @TableField("is_freeze2")
    private String isFreeze2;

    /**
     * 标识：科目是否标记为删除
     */
    @TableField("is_delete2")
    private String isDelete2;

    /**
     * 文本
     */
    @TableField("subject_text")
    private String subjectText;

    /**
     * 科目是统驭科目
     */
    @TableField("is_tally")
    private String isTally;

    /**
     * 货币码
     */
    @TableField("currency_code")
    private String currencyCode;

    /**
     * 标识：仅以本币管理余额
     */
    @TableField("is_only_manage_currency")
    private String isOnlyManageCurrency;

    /**
     * 标识：是否只能自动过账到科目
     */
    @TableField("is_auto_post")
    private String isAutoPost;

    /**
     * 删除标记(0-正常，1-删除)
     */
    @TableField("delete_flag")
    private Integer deleteFlag;
}
