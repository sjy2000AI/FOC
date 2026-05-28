package cn.wilmar.train.service.impl;

import java.util.List;

import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.CourseDirectoryMapper;
import cn.wilmar.train.domain.CourseDirectory;
import cn.wilmar.train.service.ICourseDirectoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 共享中心课程Service业务层处理
 * 
 * @author kongjie
 * @date 2024-03-13
 */
@Service
public class CourseDirectoryServiceImpl extends ServiceImpl<CourseDirectoryMapper, CourseDirectory> implements ICourseDirectoryService
{
    @Autowired
    private CourseDirectoryMapper courseDirectoryMapper;

    private static final Logger log = LoggerFactory.getLogger(CourseDirectoryServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 共享中心课程主键
     * @return 共享中心课程
     */
    @Slave
    @Override
    public CourseDirectory selectCourseDirectoryById(String id) {
        return courseDirectoryMapper.selectById(id);
    }

    /**
     * 查询列表
     * 
     * @param courseDirectory 共享中心课程
     * @return 共享中心课程
     */
    @Slave
    @Override
    public List<CourseDirectory> selectCourseDirectoryList(CourseDirectory courseDirectory) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<CourseDirectory> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(courseDirectory.getXxx()), CourseDirectory::getXxx, courseDirectory.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return courseDirectoryMapper.selectCourseDirectoryList(courseDirectory);
    }

    /**
     * 新增
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    @Override
    public boolean insertCourseDirectory(CourseDirectory courseDirectory) {
        courseDirectory.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(courseDirectory);
    }

    /**
     * 修改
     * 
     * @param courseDirectory 共享中心课程
     * @return 结果
     */
    @Override
    public boolean updateCourseDirectory(CourseDirectory courseDirectory)
    {
        courseDirectory.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(courseDirectory);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的共享中心课程主键
     * @return 结果
     */
    @Override
    public boolean deleteCourseDirectoryByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 共享中心课程主键
     * @return 结果
     */
    @Override
    public boolean deleteCourseDirectoryById(String id)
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
    public String importCourseDirectory(List<CourseDirectory> dataList, boolean updateSupport, String operName)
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
