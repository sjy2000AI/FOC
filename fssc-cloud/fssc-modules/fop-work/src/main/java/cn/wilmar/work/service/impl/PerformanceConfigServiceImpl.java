package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceConfigMapper;
import cn.wilmar.work.domain.PerformanceConfig;
import cn.wilmar.work.service.IPerformanceConfigService;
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
 * 绩效指模块主数据配置Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-08-20
 */
@Service
public class PerformanceConfigServiceImpl extends ServiceImpl<PerformanceConfigMapper, PerformanceConfig> implements IPerformanceConfigService
{
    @Autowired
    private PerformanceConfigMapper performanceConfigMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceConfigServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 绩效指模块主数据配置
     */
    @Slave
    @Override
    public PerformanceConfig selectPerformanceConfigById(String id) {
        LambdaQueryWrapper<PerformanceConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceConfig::getId, id)
            .orderByDesc(PerformanceConfig::getCreateTime)
            .last("limit 1");
        return performanceConfigMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 绩效指模块主数据配置
     */
    @Slave
    @Override
    public List<PerformanceConfig> selectPerformanceConfigList(PerformanceConfig performanceConfig) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceConfig.getXxx()), PerformanceConfig::getXxx, performanceConfig.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceConfigMapper.selectPerformanceConfigList(performanceConfig);
    }

    /**
     * 新增
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    @Override
    public boolean insertPerformanceConfig(PerformanceConfig performanceConfig) {
        performanceConfig.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceConfig);
    }

    /**
     * 修改
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    @Override
    public boolean updatePerformanceConfig(PerformanceConfig performanceConfig)
    {
        performanceConfig.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceConfig);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效指模块主数据配置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceConfigByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceConfigById(String id)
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
    public String importPerformanceConfig(List<PerformanceConfig> dataList, boolean updateSupport, String operName)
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

    /**
     * 根据字典类型查询字典数据
     *
     * @param myPost 字典类型
     * @return 字典数据集合信息
     */
    @Slave
    @Override
    public List<PerformanceConfig> selectDictDataByPost(String myPost)
    {
        List<PerformanceConfig> dictDatas = performanceConfigMapper.selectDictDataByPost(myPost);
        if (StringUtils.isNotEmpty(dictDatas))
        {
            return dictDatas;
        }
        return null;
    }

    /**
     * 根据字典类型查询字典数据（主题）
     *
     * @return 字典数据集合信息
     */
    @Slave
    @Override
    public List<PerformanceConfig> selectTitle()
    {
        List<PerformanceConfig> dictDatasTitle = performanceConfigMapper.selectTitle();
        if (StringUtils.isNotEmpty(dictDatasTitle))
        {
            return dictDatasTitle;
        }
        return null;
    }
}
