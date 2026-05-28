package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;

/**
 * 评估类与科目对应关系实体类
 */
@TableName(value = "mdm_sap_evaclass_account")
@Data
public class MdmSapEvaClassAccount extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评估类
     */
    private String evalClass;

    /**
     * 评估类描述
     */
    private String evalClassName;

    /**
     * 科目
     */
    private String glAccount;

    /**
     * 科目描述
     */
    private String glAccountName;

    /**
     * 备注
     */
    private String remark;
}
