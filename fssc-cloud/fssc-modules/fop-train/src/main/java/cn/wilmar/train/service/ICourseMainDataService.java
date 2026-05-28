package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.CourseMainData;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 共享中心课程主数据Service接口
 * 
 * @author kongjie
 * @date 2024-03-12
 */
public interface ICourseMainDataService extends IService<CourseMainData>
{
    /**
     * 查询
     * 
     * @param id 共享中心课程主数据主键
     * @return 共享中心课程主数据
     */
    public CourseMainData selectCourseMainDataById(String id);

    /**
     * 查询列表
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 共享中心课程主数据集合
     */
    public List<CourseMainData> selectCourseMainDataList(CourseMainData courseMainData);

    /**
     * 新增
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    public boolean insertCourseMainData(CourseMainData courseMainData);

    /**
     * 修改
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    public boolean updateCourseMainData(CourseMainData courseMainData);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的共享中心课程主数据主键集合
     * @return 结果
     */
    public boolean deleteCourseMainDataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 共享中心课程主数据主键
     * @return 结果
     */
    public boolean deleteCourseMainDataById(String id);

    /**
     * 导入
     *
     */
    public String importCourseMainData(List<CourseMainData> dataList, boolean updateSupport, String operName);
}
