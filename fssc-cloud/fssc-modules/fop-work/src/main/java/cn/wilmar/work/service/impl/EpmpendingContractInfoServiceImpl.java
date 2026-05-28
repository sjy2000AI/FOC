package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.EpmpendingContractInfoMapper;
import cn.wilmar.work.domain.EpmpendingContractInfo;
import cn.wilmar.work.service.IEpmpendingContractInfoService;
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
 * epm传送合同Service业务层处理
 * 
 * @author lujunda
 * @date 2025-01-24
 */
@Service
public class EpmpendingContractInfoServiceImpl extends ServiceImpl<EpmpendingContractInfoMapper, EpmpendingContractInfo> implements IEpmpendingContractInfoService
{
    @Autowired
    private EpmpendingContractInfoMapper epmpendingContractInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(EpmpendingContractInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id epm传送合同主键
     * @return epm传送合同
     */
    @Override
    public EpmpendingContractInfo selectEpmpendingContractInfoById(String id) {
        LambdaQueryWrapper<EpmpendingContractInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingContractInfo::getId, id)
            .orderByDesc(EpmpendingContractInfo::getCreateTime)
            .last("limit 1");
        return epmpendingContractInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return epm传送合同
     */
    @Override
    public List<EpmpendingContractInfo> selectEpmpendingContractInfoList(EpmpendingContractInfo epmpendingContractInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<EpmpendingContractInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(epmpendingContractInfo.getXxx()), EpmpendingContractInfo::getXxx, epmpendingContractInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return epmpendingContractInfoMapper.selectEpmpendingContractInfoList(epmpendingContractInfo);
    }

    /**
     * 新增
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    @Override
    public boolean insertEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo) {
        epmpendingContractInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(epmpendingContractInfo);
    }

    /**
     * 修改
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    @Override
    public boolean updateEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo)
    {
        epmpendingContractInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(epmpendingContractInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的epm传送合同主键
     * @return 结果
     */
    @Override
    public boolean deleteEpmpendingContractInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id epm传送合同主键
     * @return 结果
     */
    @Override
    public boolean deleteEpmpendingContractInfoById(String id)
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
    public String importEpmpendingContractInfo(List<EpmpendingContractInfo> dataList, boolean updateSupport, String operName)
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
    public List<EpmpendingContractInfo> getFiles(String documentNumber, Integer pushTimes) {
        return epmpendingContractInfoMapper.getFiles(documentNumber,pushTimes);
    }

    @Override
    public boolean isContractInfoExists(EpmpendingContractInfo epmpendingContractInfo) {
        LambdaQueryWrapper<EpmpendingContractInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingContractInfo::getDocumentNumber, epmpendingContractInfo.getDocumentNumber())
                .eq(EpmpendingContractInfo::getPushTimes, epmpendingContractInfo.getPushTimes())
                .eq(EpmpendingContractInfo::getOriginContractCode, epmpendingContractInfo.getOriginContractCode())
                .eq(EpmpendingContractInfo::getOriginContractUrl, epmpendingContractInfo.getOriginContractUrl());
        return count(wrapper) > 0;
    }


}
