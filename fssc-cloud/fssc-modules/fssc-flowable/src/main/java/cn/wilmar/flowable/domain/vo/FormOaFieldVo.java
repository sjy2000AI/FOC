package cn.wilmar.flowable.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * 
 * @TableName form_oa_field
 * @author zhouming
 */
@Data
public class FormOaFieldVo implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 单据id
     */
    private String formId;

    /**
     * 单据名称
     */
    private String formName;

    /**
     * 字段ID
     */
    private String filedId;

    /**
     * 字段名称
     */
    private String filedName;

    /**
     * 字段类型
     */
    private String filedType;

    /**
     * 显示顺序
     */
    private String orderNo;

    /**
     * 字段分组
     */
    private String filedGroup;

    /**
     * 字段值来源表
     */
    private String fieldValueRef;

    /**
     * 字段名
     */
    private String fieldAlias;

    /**
     * 是否明细表（Y 是）
     */
    private String isDetailTable;

    /**
     * OA返回的表名称
     */
    private String oaTableId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}