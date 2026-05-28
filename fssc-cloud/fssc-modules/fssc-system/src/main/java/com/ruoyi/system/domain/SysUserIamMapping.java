package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * IAM和FSSC员工关联关系配置
 * @TableName sys_user_iam_mapping
 * @author zhouming
 */
@TableName(value ="sys_user_iam_mapping")
@Data
public class SysUserIamMapping implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * IAM员工号
     */
    private String userIdSap;

    /**
     * FSSC员工号
     */
    private String userIdFssc;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}