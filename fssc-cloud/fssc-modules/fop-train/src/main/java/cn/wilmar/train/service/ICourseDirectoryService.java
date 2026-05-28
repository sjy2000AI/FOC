package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.CourseDirectory;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 共享中心课程Service接口
 * 
 * @author kongjie
 * @date 2024-03-13
 */
public interface ICourseDirectoryService extends IService<CourseDirectory>
{
    /**
     * 查询
     * 
     * @param id 共享中心课程主键
     * @return 共享中心课程
     */
    public CourseDirectory selectCourseDirectoryById(String id);

    /**
     * 查询列表
     * 
     * @param courseDirectory 共享中心课程
     * @return 共享中心课程集合
     */
    public List<CourseDirectory> selectCourseDirectoryList(CourseDirectory courseDirectory);

    /**
     * 新增
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    public boolean insertCourseDirectory(CourseDirectory courseDirectory);

    /**
     * 修改
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    public boolean updateCourseDirectory(CourseDirectory courseDirectory);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的共享中心课程主键集合
     * @return 结果
     */
    public boolean deleteCourseDirectoryByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 共享中心课程主键
     * @return 结果
     */
    public boolean deleteCourseDirectoryById(String id);

    /**
     * 导入
     *
     */
    public String importCourseDirectory(List<CourseDirectory> dataList, boolean updateSupport, String operName);
}
