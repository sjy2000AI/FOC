package cn.wilmar.work.service.impl;

import java.util.Date;
import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.SpilitDataConfigMapper;
import cn.wilmar.work.domain.SpilitDataConfig;
import cn.wilmar.work.service.ISpilitDataConfigService;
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
 * 拆分配置Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-01-13
 */
@Service
public class SpilitDataConfigServiceImpl extends ServiceImpl<SpilitDataConfigMapper, SpilitDataConfig> implements ISpilitDataConfigService
{
    @Autowired
    private SpilitDataConfigMapper spilitDataConfigMapper;

    private static final Logger log = LoggerFactory.getLogger(SpilitDataConfigServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 拆分配置主键
     * @return 拆分配置
     */
    @Slave
    @Override
    public SpilitDataConfig selectSpilitDataConfigById(String id) {
        LambdaQueryWrapper<SpilitDataConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpilitDataConfig::getId, id)
            .orderByDesc(SpilitDataConfig::getCreateTime)
            .last("limit 1");
        return spilitDataConfigMapper.selectOne(wrapper);
    }


    /**
     * 根据时间去查询表格
     */
      @Override
    public SpilitDataConfig findConfigsByTime(String targetTime, String name) {
        LambdaQueryWrapper<SpilitDataConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpilitDataConfig::getDataTableType, name)
                .le(SpilitDataConfig::getDataStartTime, targetTime).ge(SpilitDataConfig::getDataEndTime, targetTime)
                .last("limit 1");
        return spilitDataConfigMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param spilitDataConfig 拆分配置
     * @return 拆分配置
     */
    @Slave
    @Override
    public List<SpilitDataConfig> selectSpilitDataConfigList(SpilitDataConfig spilitDataConfig) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<SpilitDataConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(spilitDataConfig.getXxx()), SpilitDataConfig::getXxx, spilitDataConfig.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return spilitDataConfigMapper.selectSpilitDataConfigList(spilitDataConfig);
    }

    /**
     * 新增
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    @Override
    public boolean insertSpilitDataConfig(SpilitDataConfig spilitDataConfig) {
        spilitDataConfig.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(spilitDataConfig);
    }

    /**
     * 修改
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    @Override
    public boolean updateSpilitDataConfig(SpilitDataConfig spilitDataConfig)
    {
        spilitDataConfig.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(spilitDataConfig);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的拆分配置主键
     * @return 结果
     */
    @Override
    public boolean deleteSpilitDataConfigByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 拆分配置主键
     * @return 结果
     */
    @Override
    public boolean deleteSpilitDataConfigById(String id)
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
    public String importSpilitDataConfig(List<SpilitDataConfig> dataList, boolean updateSupport, String operName)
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
