package cn.wilmar.train.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 共享中心课程对象 train_course_directory
 * 
 * @author kongjie
 * @date 2024-03-13
 */
@Data
public class CourseDirectory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private String id;

    /** 主数据id */
    @Excel(name = "主数据id")
    private String mainDataId;

    /** 课程编码 */
    @Excel(name = "课程编码")
    private String courseCode;

    /** 课程名 */
    @Excel(name = "课程名")
    private String courseName;

    /** 课程图片url */
    @Excel(name = "课程图片url")
    private String imgUrl;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;



}
