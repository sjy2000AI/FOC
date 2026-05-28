package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkBussinessInfoMapper;
import cn.wilmar.work.domain.WorkBussinessInfo;
import cn.wilmar.work.service.IWorkBussinessInfoService;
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
 * 上线企业附件Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
@Service
public class WorkBussinessInfoServiceImpl extends ServiceImpl<WorkBussinessInfoMapper, WorkBussinessInfo> implements IWorkBussinessInfoService
{
    @Autowired
    private WorkBussinessInfoMapper workBussinessInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(WorkBussinessInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 上线企业附件主键
     * @return 上线企业附件
     */
    @Slave
    @Override
    public WorkBussinessInfo selectWorkBussinessInfoById(String id) {
        LambdaQueryWrapper<WorkBussinessInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkBussinessInfo::getId, id)
            .orderByDesc(WorkBussinessInfo::getCreateTime)
            .last("limit 1");
        return workBussinessInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 上线企业附件
     */
    @Slave
    @Override
    public List<WorkBussinessInfo> selectWorkBussinessInfoList(WorkBussinessInfo workBussinessInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<WorkBussinessInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(workBussinessInfo.getXxx()), WorkBussinessInfo::getXxx, workBussinessInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return workBussinessInfoMapper.selectWorkBussinessInfoList(workBussinessInfo);
    }

    /**
     * 新增
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    @Override
    public boolean insertWorkBussinessInfo(WorkBussinessInfo workBussinessInfo) {
        workBussinessInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workBussinessInfo);
    }

    /**
     * 修改
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    @Override
    public boolean updateWorkBussinessInfo(WorkBussinessInfo workBussinessInfo)
    {
        workBussinessInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workBussinessInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的上线企业附件主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBussinessInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 上线企业附件主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBussinessInfoById(String id)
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
    public String importWorkBussinessInfo(List<WorkBussinessInfo> dataList, boolean updateSupport, String operName)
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
