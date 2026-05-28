package cn.wilmar.system.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.SystemLayoutCustomMapper;
import cn.wilmar.system.domain.SystemLayoutCustom;
import cn.wilmar.system.service.ISystemLayoutCustomService;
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
 * 自定义布局Service业务层处理
 * 
 * @author kongjie
 * @date 2024-04-12
 */
@Service
public class SystemLayoutCustomServiceImpl extends ServiceImpl<SystemLayoutCustomMapper, SystemLayoutCustom> implements ISystemLayoutCustomService
{
    @Autowired
    private SystemLayoutCustomMapper systemLayoutCustomMapper;

    private static final Logger log = LoggerFactory.getLogger(SystemLayoutCustomServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 自定义布局主键
     * @return 自定义布局
     */
    @Slave
    @Override
    public SystemLayoutCustom selectSystemLayoutCustomById(String id) {
        LambdaQueryWrapper<SystemLayoutCustom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemLayoutCustom::getId, id)
            .orderByDesc(SystemLayoutCustom::getCreateTime)
            .last("limit 1");
        return systemLayoutCustomMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 自定义布局
     */
    @Slave
    @Override
    public List<SystemLayoutCustom> selectSystemLayoutCustomList(SystemLayoutCustom systemLayoutCustom) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<SystemLayoutCustom> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(systemLayoutCustom.getXxx()), SystemLayoutCustom::getXxx, systemLayoutCustom.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return systemLayoutCustomMapper.selectSystemLayoutCustomList(systemLayoutCustom);
    }

    /**
     * 新增
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    @Override
    public boolean insertSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom) {
        systemLayoutCustom.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(systemLayoutCustom);
    }

    /**
     * 修改
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    @Override
    public boolean updateSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom)
    {
        systemLayoutCustom.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(systemLayoutCustom);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的自定义布局主键
     * @return 结果
     */
    @Override
    public boolean deleteSystemLayoutCustomByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 自定义布局主键
     * @return 结果
     */
    @Override
    public boolean deleteSystemLayoutCustomById(String id)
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
    public String importSystemLayoutCustom(List<SystemLayoutCustom> dataList, boolean updateSupport, String operName)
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
