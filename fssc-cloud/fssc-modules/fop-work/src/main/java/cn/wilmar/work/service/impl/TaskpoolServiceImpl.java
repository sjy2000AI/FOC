package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.TaskpoolMapper;
import cn.wilmar.work.domain.Taskpool;
import cn.wilmar.work.service.ITaskpoolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * taskPoolViewService业务层处理
 * 
 * @author lujunda
 * @date 2025-02-08
 */
@Service
public class TaskpoolServiceImpl extends ServiceImpl<TaskpoolMapper, Taskpool> implements ITaskpoolService
{
    @Autowired
    private TaskpoolMapper taskpoolMapper;

    private static final Logger log = LoggerFactory.getLogger(TaskpoolServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id taskPoolView主键
     * @return taskPoolView
     */
    @Slave
    @Override
    public Taskpool selectTaskpoolById(String id) {
        LambdaQueryWrapper<Taskpool> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Taskpool::getId, id)
            .orderByDesc(Taskpool::getCreateTime)
            .last("limit 1");
        return taskpoolMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param taskpool taskPoolView
     * @return taskPoolView
     */
    @Slave
    @Override
    public List<Taskpool> selectTaskpoolList(Taskpool taskpool) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<Taskpool> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(taskpool.getXxx()), Taskpool::getXxx, taskpool.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return taskpoolMapper.selectTaskpoolList(taskpool);
    }

    /**
     * 新增
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    @Override
    public boolean insertTaskpool(Taskpool taskpool) {
        taskpool.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(taskpool);
    }

    /**
     * 修改
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    @Override
    public boolean updateTaskpool(Taskpool taskpool)
    {
        return super.saveOrUpdate(taskpool);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的taskPoolView主键
     * @return 结果
     */
    @Override
    public boolean deleteTaskpoolByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id taskPoolView主键
     * @return 结果
     */
    @Override
    public boolean deleteTaskpoolById(String id)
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
    public String importTaskpool(List<Taskpool> dataList, boolean updateSupport, String operName)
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
