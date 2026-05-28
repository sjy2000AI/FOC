package cn.wilmar.train.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 高顿映射对象 train_gaodun_account
 * 
 * @author kongjie
 * @date 2024-02-19
 */
@Data
public class GaodunAccount extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 登录用户名 */
    @Excel(name = "登录用户名")
    private String userName;

    /** 联络员 */
    @Excel(name = "联络员")
    private String liaisonName;

    /** 高顿auth */
    @Excel(name = "高顿auth")
    private String gaodunAuth;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;



}
