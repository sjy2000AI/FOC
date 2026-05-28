package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.WorkSuggestJobStdFile;
import cn.wilmar.work.mapper.WorkSuggestJobStdFileMapper;
import cn.wilmar.work.service.IWorkSuggestJobStdFileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class WorkSuggestJobStdFileServiceImpl extends ServiceImpl<WorkSuggestJobStdFileMapper, WorkSuggestJobStdFile>
        implements IWorkSuggestJobStdFileService {

    @Override
    public List<WorkSuggestJobStdFile> selectWorkSuggestJobStdFileList(WorkSuggestJobStdFile query) {
        LambdaQueryWrapper<WorkSuggestJobStdFile> w = new LambdaQueryWrapper<>();
        w.like(StringUtils.isNotEmpty(query.getItemName()), WorkSuggestJobStdFile::getItemName, query.getItemName());
        w.eq(StringUtils.isNotEmpty(query.getStatus()), WorkSuggestJobStdFile::getStatus, query.getStatus());
        w.orderByAsc(WorkSuggestJobStdFile::getItemName);
        return list(w);
    }

    @Override
    public WorkSuggestJobStdFile selectWorkSuggestJobStdFileById(String id) {
        return getById(id);
    }

    @Override
    public boolean insertWorkSuggestJobStdFile(WorkSuggestJobStdFile entity) {
        if (StringUtils.isEmpty(entity.getItemName())) {
            throw new ServiceException("标准文件名称不能为空");
        }
        entity.setItemName(entity.getItemName().trim());
        if (StringUtils.isEmpty(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (countByItemName(entity.getItemName(), null) > 0) {
            throw new ServiceException("标准文件名称已存在：" + entity.getItemName());
        }
        entity.setCreateTime(DateUtils.getNowDate());
        return save(entity);
    }

    @Override
    public boolean updateWorkSuggestJobStdFile(WorkSuggestJobStdFile entity) {
        if (StringUtils.isEmpty(entity.getId())) {
            throw new ServiceException("主键不能为空");
        }
        if (StringUtils.isEmpty(entity.getItemName())) {
            throw new ServiceException("标准文件名称不能为空");
        }
        entity.setItemName(entity.getItemName().trim());
        if (StringUtils.isEmpty(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (countByItemName(entity.getItemName(), entity.getId()) > 0) {
            throw new ServiceException("标准文件名称已存在：" + entity.getItemName());
        }
        entity.setUpdateTime(DateUtils.getNowDate());
        return updateById(entity);
    }

    private long countByItemName(String itemName, String excludeId) {
        LambdaQueryWrapper<WorkSuggestJobStdFile> w = new LambdaQueryWrapper<>();
        w.eq(WorkSuggestJobStdFile::getItemName, itemName);
        if (StringUtils.isNotEmpty(excludeId)) {
            w.ne(WorkSuggestJobStdFile::getId, excludeId);
        }
        return count(w);
    }

    @Override
    public boolean deleteWorkSuggestJobStdFileByIds(String[] ids) {
        return removeBatchByIds(Arrays.asList(ids));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importWorkSuggestJobStdFile(List<WorkSuggestJobStdFile> dataList, boolean updateSupport, String operName) {
        if (dataList == null || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空！");
        }
        int success = 0;
        int fail = 0;
        StringBuilder failMsg = new StringBuilder();
        for (int i = 0; i < dataList.size(); i++) {
            WorkSuggestJobStdFile row = dataList.get(i);
            if (row == null || StringUtils.isEmpty(row.getItemName())) {
                fail++;
                failMsg.append("<br/>").append(i + 2).append("、名称为空，已跳过");
                continue;
            }
            row.setItemName(row.getItemName().trim());
            try {
                LambdaQueryWrapper<WorkSuggestJobStdFile> w = new LambdaQueryWrapper<>();
                w.eq(WorkSuggestJobStdFile::getItemName, row.getItemName());
                WorkSuggestJobStdFile exist = getOne(w, false);
                if (exist != null) {
                    if (updateSupport) {
                        exist.setUpdateTime(DateUtils.getNowDate());
                        updateById(exist);
                        success++;
                    } else {
                        fail++;
                        failMsg.append("<br/>").append(i + 2).append("、名称【").append(row.getItemName()).append("】已存在");
                    }
                } else {
                    row.setId(null);
                    if (StringUtils.isEmpty(row.getStatus())) {
                        row.setStatus("0");
                    }
                    row.setCreateTime(DateUtils.getNowDate());
                    save(row);
                    success++;
                }
            } catch (Exception ex) {
                fail++;
                failMsg.append("<br/>").append(i + 2).append("、").append(ex.getMessage());
            }
        }
        if (fail > 0) {
            return "导入完成。成功 " + success + " 条，失败 " + fail + " 条：" + failMsg;
        }
        return "导入成功，共 " + success + " 条";
    }
}
