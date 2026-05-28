package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.WorkSuggestCourseware;
import cn.wilmar.work.mapper.WorkSuggestCoursewareMapper;
import cn.wilmar.work.service.IWorkSuggestCoursewareService;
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
public class WorkSuggestCoursewareServiceImpl extends ServiceImpl<WorkSuggestCoursewareMapper, WorkSuggestCourseware>
        implements IWorkSuggestCoursewareService {

    @Override
    public List<WorkSuggestCourseware> selectWorkSuggestCoursewareList(WorkSuggestCourseware query) {
        LambdaQueryWrapper<WorkSuggestCourseware> w = new LambdaQueryWrapper<>();
        w.like(StringUtils.isNotEmpty(query.getItemName()), WorkSuggestCourseware::getItemName, query.getItemName());
        w.eq(StringUtils.isNotEmpty(query.getStatus()), WorkSuggestCourseware::getStatus, query.getStatus());
        w.orderByAsc(WorkSuggestCourseware::getItemName);
        return list(w);
    }

    @Override
    public WorkSuggestCourseware selectWorkSuggestCoursewareById(String id) {
        return getById(id);
    }

    @Override
    public boolean insertWorkSuggestCourseware(WorkSuggestCourseware entity) {
        if (StringUtils.isEmpty(entity.getItemName())) {
            throw new ServiceException("课件名称不能为空");
        }
        entity.setItemName(entity.getItemName().trim());
        if (StringUtils.isEmpty(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (countByItemName(entity.getItemName(), null) > 0) {
            throw new ServiceException("课件名称已存在：" + entity.getItemName());
        }
        entity.setCreateTime(DateUtils.getNowDate());
        return save(entity);
    }

    @Override
    public boolean updateWorkSuggestCourseware(WorkSuggestCourseware entity) {
        if (StringUtils.isEmpty(entity.getId())) {
            throw new ServiceException("主键不能为空");
        }
        if (StringUtils.isEmpty(entity.getItemName())) {
            throw new ServiceException("课件名称不能为空");
        }
        entity.setItemName(entity.getItemName().trim());
        if (StringUtils.isEmpty(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (countByItemName(entity.getItemName(), entity.getId()) > 0) {
            throw new ServiceException("课件名称已存在：" + entity.getItemName());
        }
        entity.setUpdateTime(DateUtils.getNowDate());
        return updateById(entity);
    }

    private long countByItemName(String itemName, String excludeId) {
        LambdaQueryWrapper<WorkSuggestCourseware> w = new LambdaQueryWrapper<>();
        w.eq(WorkSuggestCourseware::getItemName, itemName);
        if (StringUtils.isNotEmpty(excludeId)) {
            w.ne(WorkSuggestCourseware::getId, excludeId);
        }
        return count(w);
    }

    @Override
    public boolean deleteWorkSuggestCoursewareByIds(String[] ids) {
        return removeBatchByIds(Arrays.asList(ids));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importWorkSuggestCourseware(List<WorkSuggestCourseware> dataList, boolean updateSupport, String operName) {
        if (dataList == null || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空！");
        }
        int success = 0;
        int fail = 0;
        StringBuilder failMsg = new StringBuilder();
        for (int i = 0; i < dataList.size(); i++) {
            WorkSuggestCourseware row = dataList.get(i);
            if (row == null || StringUtils.isEmpty(row.getItemName())) {
                fail++;
                failMsg.append("<br/>").append(i + 2).append("、名称为空，已跳过");
                continue;
            }
            row.setItemName(row.getItemName().trim());
            try {
                LambdaQueryWrapper<WorkSuggestCourseware> w = new LambdaQueryWrapper<>();
                w.eq(WorkSuggestCourseware::getItemName, row.getItemName());
                WorkSuggestCourseware exist = getOne(w, false);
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
