package cn.wilmar.train.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 共享中心课程主数据对象 train_course_main_data
 * 
 * @author kongjie
 * @date 2024-03-12
 */
@Data
public class CourseMainData extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 一级分类id */
    @Excel(name = "课程id")
    private Long subjectId;

    @Excel(name = "课程名称")
    private String courseName;

    /** 二级分类id */
    @Excel(name = "课程分类编码")
    private Long categoryId;

    /** 一级分类名称 */
    @Excel(name = "一级分类名称")
    private String subjectName;

    /** 二级分类名称 */
    @Excel(name = "二级分类名称")
    private String categoryName;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
