package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.Epmpendinginfo;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.UploadInfoMapper;
import cn.wilmar.work.domain.UploadInfo;
import cn.wilmar.work.service.IUploadInfoService;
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
 * 上传附件模板Service业务层处理
 * 
 * @author kongjie
 * @date 2025-06-26
 */
@Service
public class UploadInfoServiceImpl extends ServiceImpl<UploadInfoMapper, UploadInfo> implements IUploadInfoService
{
    @Autowired
    private UploadInfoMapper uploadInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(UploadInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 上传附件模板主键
     * @return 上传附件模板
     */
    @Slave
    @Override
    public UploadInfo selectUploadInfoById(String id) {
        LambdaQueryWrapper<UploadInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UploadInfo::getId, id)
            .orderByDesc(UploadInfo::getCreateTime)
            .last("limit 1");
        return uploadInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param uploadInfo 上传附件模板
     * @return 上传附件模板
     */
    @Slave
    @Override
    public List<UploadInfo> selectUploadInfoList(UploadInfo uploadInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<UploadInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(uploadInfo.getXxx()), UploadInfo::getXxx, uploadInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return uploadInfoMapper.selectUploadInfoList(uploadInfo);
    }

    /**
     * 新增
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    @Override
    public boolean insertUploadInfo(UploadInfo uploadInfo) {
        uploadInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(uploadInfo);
    }

    /**
     * 修改
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    @Override
    public boolean updateUploadInfo(UploadInfo uploadInfo)
    {
        uploadInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(uploadInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的上传附件模板主键
     * @return 结果
     */
    @Override
    public boolean deleteUploadInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 上传附件模板主键
     * @return 结果
     */
    @Override
    public boolean deleteUploadInfoById(String id)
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
    public String importUploadInfo(List<UploadInfo> dataList, boolean updateSupport, String operName)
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
    public void addFile(List<UploadInfo> uploadInfos){
        for(UploadInfo uploadInfo :uploadInfos){
            uploadInfo.setCreateTime(DateUtils.getNowDate());
            uploadInfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            uploadInfoMapper.addFile(uploadInfo);
        }
    }

    @Override
    public List<UploadInfo>getFiles(String type){
        return uploadInfoMapper.getFiles(type);
    }
}
