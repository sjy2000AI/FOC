package com.ruoyi.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.file.domain.vo.FileFormInfoVO;
import com.ruoyi.file.mapper.FileFormInfoMapper;
import com.ruoyi.file.service.IFileFormInfoService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【file_form_info】的数据库操作Service实现
 * @date 2024-03-25 15:24:33
 */
@Service
public class FileFormInfoServiceImpl extends ServiceImpl<FileFormInfoMapper, FileFormInfo>
        implements IFileFormInfoService {

    @Slave
    @Override
    public List<FileFormInfo> listByBusinessId(String businessId) {
        return list(
                new LambdaQueryWrapper<FileFormInfo>()
                        .eq(FileFormInfo::getBusinessId, businessId)
                        .eq(FileFormInfo::getDelFlag, CommonConstants.NORMAL)
        );
    }

    @Slave
    @Override
    public List<FileFormInfo> fuzzySearchByBizId(String businessId) {
        return list(
                new LambdaQueryWrapper<FileFormInfo>()
                        .like(FileFormInfo::getBusinessId, businessId)
                        .eq(FileFormInfo::getDelFlag, CommonConstants.NORMAL)
        );
    }

    @Slave
    @Override
    public List<FileFormInfo> listByCondition(FileFormInfoVO fileFormInfoVO) {
        return list(
                new LambdaQueryWrapper<FileFormInfo>()
                        .eq(FileFormInfo::getBusinessId, fileFormInfoVO.getBusinessId())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileKey()), FileFormInfo::getFileKey, fileFormInfoVO.getFileKey())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileSource()), FileFormInfo::getFileSource, fileFormInfoVO.getFileSource())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileType()), FileFormInfo::getFileType, fileFormInfoVO.getFileType())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileBussType()), FileFormInfo::getFileBussType, fileFormInfoVO.getFileBussType())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileUploadFlag()), FileFormInfo::getFileUploadFlag, fileFormInfoVO.getFileUploadFlag())
                        .eq(StringUtils.isNotEmpty(fileFormInfoVO.getFileGroup()), FileFormInfo::getFileGroup, fileFormInfoVO.getFileGroup())
                        .eq(FileFormInfo::getDelFlag, CommonConstants.NORMAL)
        );
    }

    @Override
    public boolean deleteByIdsLogical(Long[] ids) {
        return super.update(
                new LambdaUpdateWrapper<FileFormInfo>()
                        .set(FileFormInfo::getDelFlag, CommonConstants.DELETED)
                        .in(FileFormInfo::getId, Arrays.stream(ids).toList())
        );
    }

    @Override
    public boolean deleteByIds(Long[] ids) {
        return super.removeBatchByIds(Arrays.stream(ids).toList());
    }

    @Slave
    @Override
    public Long countFile(String businessId) {
        return count(
                new LambdaUpdateWrapper<FileFormInfo>()
                        .eq(FileFormInfo::getBusinessId, businessId)
        );
    }

    @Slave
    @Override
    public List<FileFormInfo> getItemFileList(String businessId) {
        return list(
                new LambdaQueryWrapper<FileFormInfo>()
                        .like(FileFormInfo::getBusinessId, businessId)
                        .eq(FileFormInfo::getDelFlag, CommonConstants.NORMAL)
        );
    }
}




