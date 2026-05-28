package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.GettasklistConfigMapper;
import cn.wilmar.work.domain.GettasklistConfig;
import cn.wilmar.work.service.IGettasklistConfigService;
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
 * 多部门用户配置Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-01
 */
@Service
public class GettasklistConfigServiceImpl extends ServiceImpl<GettasklistConfigMapper, GettasklistConfig> implements IGettasklistConfigService
{
    @Autowired
    private GettasklistConfigMapper gettasklistConfigMapper;

    private static final Logger log = LoggerFactory.getLogger(GettasklistConfigServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 多部门用户配置主键
     * @return 多部门用户配置
     */
    @Slave
    @Override
    public GettasklistConfig selectGettasklistConfigById(String id) {
        LambdaQueryWrapper<GettasklistConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GettasklistConfig::getId, id)
            .orderByDesc(GettasklistConfig::getCreateTime)
            .last("limit 1");
        return gettasklistConfigMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 多部门用户配置
     */
    @Slave
    @Override
    public List<GettasklistConfig> selectGettasklistConfigList(GettasklistConfig gettasklistConfig) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<GettasklistConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(gettasklistConfig.getXxx()), GettasklistConfig::getXxx, gettasklistConfig.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return gettasklistConfigMapper.selectGettasklistConfigList(gettasklistConfig);
    }

    /**
     * 新增
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    @Override
    public boolean insertGettasklistConfig(GettasklistConfig gettasklistConfig) {
        gettasklistConfig.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(gettasklistConfig);
    }

    /**
     * 修改
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    @Override
    public boolean updateGettasklistConfig(GettasklistConfig gettasklistConfig)
    {
        gettasklistConfig.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(gettasklistConfig);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的多部门用户配置主键
     * @return 结果
     */
    @Override
    public boolean deleteGettasklistConfigByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 多部门用户配置主键
     * @return 结果
     */
    @Override
    public boolean deleteGettasklistConfigById(String id)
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
    public String importGettasklistConfig(List<GettasklistConfig> dataList, boolean updateSupport, String operName)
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
