package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkBussinessInfoFocMapper;
import cn.wilmar.work.domain.WorkBussinessInfoFoc;
import cn.wilmar.work.service.IWorkBussinessInfoFocService;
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
 * foc上线企业附件Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
@Service
public class WorkBussinessInfoFocServiceImpl extends ServiceImpl<WorkBussinessInfoFocMapper, WorkBussinessInfoFoc> implements IWorkBussinessInfoFocService
{
    @Autowired
    private WorkBussinessInfoFocMapper workBussinessInfoFocMapper;

    private static final Logger log = LoggerFactory.getLogger(WorkBussinessInfoFocServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id foc上线企业附件主键
     * @return foc上线企业附件
     */
    @Slave
    @Override
    public WorkBussinessInfoFoc selectWorkBussinessInfoFocById(String id) {
        LambdaQueryWrapper<WorkBussinessInfoFoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkBussinessInfoFoc::getId, id)
            .orderByDesc(WorkBussinessInfoFoc::getCreateTime)
            .last("limit 1");
        return workBussinessInfoFocMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return foc上线企业附件
     */
    @Slave
    @Override
    public List<WorkBussinessInfoFoc> selectWorkBussinessInfoFocList(WorkBussinessInfoFoc workBussinessInfoFoc) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<WorkBussinessInfoFoc> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(workBussinessInfoFoc.getXxx()), WorkBussinessInfoFoc::getXxx, workBussinessInfoFoc.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return workBussinessInfoFocMapper.selectWorkBussinessInfoFocList(workBussinessInfoFoc);
    }

    /**
     * 新增
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    @Override
    public boolean insertWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc) {
        workBussinessInfoFoc.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workBussinessInfoFoc);
    }

    /**
     * 修改
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    @Override
    public boolean updateWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc)
    {
        workBussinessInfoFoc.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workBussinessInfoFoc);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的foc上线企业附件主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBussinessInfoFocByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id foc上线企业附件主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBussinessInfoFocById(String id)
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
    public String importWorkBussinessInfoFoc(List<WorkBussinessInfoFoc> dataList, boolean updateSupport, String operName)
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
