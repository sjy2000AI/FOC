package cn.wilmar.train.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.CourseMainDataMapper;
import cn.wilmar.train.domain.CourseMainData;
import cn.wilmar.train.service.ICourseMainDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 共享中心课程主数据Service业务层处理
 * 
 * @author kongjie
 * @date 2024-03-12
 */
@Service
public class CourseMainDataServiceImpl extends ServiceImpl<CourseMainDataMapper, CourseMainData> implements ICourseMainDataService
{
    @Autowired
    private CourseMainDataMapper courseMainDataMapper;

    private static final Logger log = LoggerFactory.getLogger(CourseMainDataServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 共享中心课程主数据主键
     * @return 共享中心课程主数据
     */
    @Slave
    @Override
    public CourseMainData selectCourseMainDataById(String id) {
        return courseMainDataMapper.selectById(id);
    }

    /**
     * 查询列表
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 共享中心课程主数据
     */
    @Slave
    @Override
    public List<CourseMainData> selectCourseMainDataList(CourseMainData courseMainData) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<CourseMainData> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(courseMainData.getXxx()), CourseMainData::getXxx, courseMainData.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return courseMainDataMapper.selectCourseMainDataList(courseMainData);
    }

    /**
     * 新增
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    @Override
    public boolean insertCourseMainData(CourseMainData courseMainData) {
        courseMainData.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(courseMainData);
    }

    /**
     * 修改
     * 
     * @param courseMainData 共享中心课程主数据
     * @return 结果
     */
    @Override
    public boolean updateCourseMainData(CourseMainData courseMainData)
    {
        courseMainData.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(courseMainData);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的共享中心课程主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteCourseMainDataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 共享中心课程主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteCourseMainDataById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importCourseMainData(List<CourseMainData> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
