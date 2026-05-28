package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ModuleConfigVisibleMapper;
import cn.wilmar.work.domain.ModuleConfigVisible;
import cn.wilmar.work.service.IModuleConfigVisibleService;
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
 * 瑕疵模块显隐配置
Service业务层处理
 * 
 * @author lujunda
 * @date 2025-06-25
 */
@Service
public class ModuleConfigVisibleServiceImpl extends ServiceImpl<ModuleConfigVisibleMapper, ModuleConfigVisible> implements IModuleConfigVisibleService
{
    @Autowired
    private ModuleConfigVisibleMapper moduleConfigVisibleMapper;

    private static final Logger log = LoggerFactory.getLogger(ModuleConfigVisibleServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 瑕疵模块显隐配置

     */
    @Slave
    @Override
    public ModuleConfigVisible selectModuleConfigVisibleById(String id) {
        LambdaQueryWrapper<ModuleConfigVisible> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModuleConfigVisible::getId, id)
            .orderByDesc(ModuleConfigVisible::getCreateTime)
            .last("limit 1");
        return moduleConfigVisibleMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 瑕疵模块显隐配置

     */
    @Slave
    @Override
    public List<ModuleConfigVisible> selectModuleConfigVisibleList(ModuleConfigVisible moduleConfigVisible) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<ModuleConfigVisible> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(moduleConfigVisible.getXxx()), ModuleConfigVisible::getXxx, moduleConfigVisible.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return moduleConfigVisibleMapper.selectModuleConfigVisibleList(moduleConfigVisible);
    }

    /**
     * 新增
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    @Override
    public boolean insertModuleConfigVisible(ModuleConfigVisible moduleConfigVisible) {
        moduleConfigVisible.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(moduleConfigVisible);
    }

    /**
     * 修改
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    @Override
    public boolean updateModuleConfigVisible(ModuleConfigVisible moduleConfigVisible)
    {
        moduleConfigVisible.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(moduleConfigVisible);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵模块显隐配置
主键
     * @return 结果
     */
    @Override
    public boolean deleteModuleConfigVisibleByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 结果
     */
    @Override
    public boolean deleteModuleConfigVisibleById(String id)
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
    public String importModuleConfigVisible(List<ModuleConfigVisible> dataList, boolean updateSupport, String operName)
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

    @Override
    public ModuleConfigVisible getFlawModuleVisibleByParams(ModuleConfigVisible moduleConfigVisible) {
        return moduleConfigVisibleMapper.getFlawModuleVisibleByParams(moduleConfigVisible);
    }

}
