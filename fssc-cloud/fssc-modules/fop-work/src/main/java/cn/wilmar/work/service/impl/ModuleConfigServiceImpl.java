package cn.wilmar.work.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ModuleConfigMapper;
import cn.wilmar.work.domain.ModuleConfig;
import cn.wilmar.work.service.IModuleConfigService;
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
 * 模块上线时间配置Service业务层处理
 * 
 * @author lujunda
 * @date 2025-05-16
 */
@Service
public class ModuleConfigServiceImpl extends ServiceImpl<ModuleConfigMapper, ModuleConfig> implements IModuleConfigService
{
    @Autowired
    private ModuleConfigMapper moduleConfigMapper;

    private static final Logger log = LoggerFactory.getLogger(ModuleConfigServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 模块上线时间配置主键
     * @return 模块上线时间配置
     */
    @Slave
    @Override
    public ModuleConfig selectModuleConfigById(String id) {
        LambdaQueryWrapper<ModuleConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModuleConfig::getId, id)
            .orderByDesc(ModuleConfig::getCreateTime)
            .last("limit 1");
        return moduleConfigMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 模块上线时间配置
     */
    @Slave
    @Override
    public List<ModuleConfig> selectModuleConfigList(ModuleConfig moduleConfig) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<ModuleConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(moduleConfig.getXxx()), ModuleConfig::getXxx, moduleConfig.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return moduleConfigMapper.selectModuleConfigList(moduleConfig);
    }

    /**
     * 新增
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    @Override
    public boolean insertModuleConfig(ModuleConfig moduleConfig) {
        moduleConfig.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(moduleConfig);
    }

    /**
     * 修改
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    @Override
    public boolean updateModuleConfig(ModuleConfig moduleConfig)
    {
        moduleConfig.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(moduleConfig);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的模块上线时间配置主键
     * @return 结果
     */
    @Override
    public boolean deleteModuleConfigByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 模块上线时间配置主键
     * @return 结果
     */
    @Override
    public boolean deleteModuleConfigById(String id)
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
    public String importModuleConfig(List<ModuleConfig> dataList, boolean updateSupport, String operName)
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
    public ModuleConfig getModuleByModuleDetail(String moduleDetail) {
        return this.getOne(new QueryWrapper<ModuleConfig>()
                .eq("module_detail", moduleDetail));
    }


}
