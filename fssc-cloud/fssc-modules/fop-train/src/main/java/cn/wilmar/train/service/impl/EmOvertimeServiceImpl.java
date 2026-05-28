package cn.wilmar.train.service.impl;

import cn.wilmar.train.service.IEmOvertimeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import cn.wilmar.train.domain.EmOvertime;
import cn.wilmar.train.mapper.EmOvertimeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 员工加班信息Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-04-25
 */
@Service
public class EmOvertimeServiceImpl extends ServiceImpl<EmOvertimeMapper, EmOvertime> implements IEmOvertimeService
{
    @Autowired
    private EmOvertimeMapper emOvertimeMapper;

    private static final Logger log = LoggerFactory.getLogger(EmOvertimeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param ids 员工加班信息主键
     * @return 员工加班信息
     */
    @Slave
    @Override
    public EmOvertime selectEmOvertimeByIds(Long ids) {
        LambdaQueryWrapper<EmOvertime> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmOvertime::getId, ids)
            .orderByDesc(EmOvertime::getCreateTime)
            .last("limit 1");
        return emOvertimeMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param emOvertime 员工加班信息
     * @return 员工加班信息
     */
    @Slave
    @Override
    public List<EmOvertime> selectEmOvertimeList(EmOvertime emOvertime) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<EmOvertime> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(emOvertime.getXxx()), EmOvertime::getXxx, emOvertime.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return emOvertimeMapper.selectEmOvertimeList(emOvertime);
    }

    /**
     * 新增
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    @Override
    public boolean insertEmOvertime(EmOvertime emOvertime) {
        emOvertime.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(emOvertime);
    }

    /**
     * 修改
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    @Override
    public boolean updateEmOvertime(EmOvertime emOvertime)
    {
        emOvertime.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(emOvertime);
    }

    /**
     * 批量删除
     * 
     * @param idss 需要删除的员工加班信息主键
     * @return 结果
     */
    @Override
    public boolean deleteEmOvertimeByIdss(Long[] idss)
    {
        return super.removeBatchByIds(Arrays.asList(idss));
    }

    /**
     * 删除单个
     * 
     * @param ids 员工加班信息主键
     * @return 结果
     */
    @Override
    public boolean deleteEmOvertimeByIds(Long ids)
    {
        return super.removeById(ids);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importEmOvertime(List<EmOvertime> dataList, boolean updateSupport, String operName)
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
