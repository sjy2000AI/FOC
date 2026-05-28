package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.CourseDirectory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 共享中心课程Mapper接口
 * 
 * @author kongjie
 * @date 2024-03-13
 */
public interface CourseDirectoryMapper extends BaseMapper<CourseDirectory>
{
    /**
     * 查询共享中心课程
     * 
     * @param id 共享中心课程主键
     * @return 共享中心课程
     */
    public CourseDirectory selectCourseDirectoryById(String id);

    /**
     * 查询共享中心课程列表
     * 
     * @param courseDirectory 共享中心课程
     * @return 共享中心课程集合
     */
    public List<CourseDirectory> selectCourseDirectoryList(CourseDirectory courseDirectory);

    /**
     * 新增共享中心课程
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    public int insertCourseDirectory(CourseDirectory courseDirectory);

    /**
     * 修改共享中心课程
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    public int updateCourseDirectory(CourseDirectory courseDirectory);

    /**
     * 删除共享中心课程
     * 
     * @param id 共享中心课程主键
     * @return 结果
     */
    public int deleteCourseDirectoryById(String id);

    /**
     * 批量删除共享中心课程
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCourseDirectoryByIds(String[] ids);
}
