package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 编码映射字典（用于把业务编码映射为外部系统ID等）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_code_mapping")
public class WorkCodeMapping extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 映射类型（同一类型下 sourceKey 唯一）
     */
    private String mapType;

    /**
     * 源编码/源值（如：S02001、费用共享）
     */
    private String sourceKey;

    /**
     * 目标值（如：OA 主数据 ID）
     */
    private String targetValue;

    /**
     * 备注
     */
    private String remark;

    /**
     * 排序（可选）
     */
    private Long sortNo;

    /**
     * 是否删除
     */
    @TableLogic
    private String isDeleted;
}

