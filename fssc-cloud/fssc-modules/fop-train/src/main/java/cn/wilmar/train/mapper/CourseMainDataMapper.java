package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.CourseMainData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 共享中心课程主数据Mapper接口
 * 
 * @author kongjie
 * @date 2024-03-12
 */
public interface CourseMainDataMapper extends BaseMapper<CourseMainData>
{
    /**
     * 查询共享中心课程主数据
     * 
     * @param id 共享中心课程主数据主键
     * @return 共享中心课程主数据
     */
    public CourseMainData selectCourseMainDataById(String id);

    /**
     * 查询共享中心课程主数据列表
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 共享中心课程主数据集合
     */
    public List<CourseMainData> selectCourseMainDataList(CourseMainData courseMainData);

    /**
     * 新增共享中心课程主数据
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    public int insertCourseMainData(CourseMainData courseMainData);

    /**
     * 修改共享中心课程主数据
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    public int updateCourseMainData(CourseMainData courseMainData);

    /**
     * 删除共享中心课程主数据
     * 
     * @param id 共享中心课程主数据主键
     * @return 结果
     */
    public int deleteCourseMainDataById(String id);

    /**
     * 批量删除共享中心课程主数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCourseMainDataByIds(String[] ids);
}
