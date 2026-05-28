package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkFirstpageLayoutMapper;
import cn.wilmar.work.domain.WorkFirstpageLayout;
import cn.wilmar.work.service.IWorkFirstpageLayoutService;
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
 * 首页个人配置Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@Service
public class WorkFirstpageLayoutServiceImpl extends ServiceImpl<WorkFirstpageLayoutMapper, WorkFirstpageLayout> implements IWorkFirstpageLayoutService
{
    @Autowired
    private WorkFirstpageLayoutMapper workFirstpageLayoutMapper;

    private static final Logger log = LoggerFactory.getLogger(WorkFirstpageLayoutServiceImpl.class);

    /**
     * 保存用户首页布局配置（根据userCode和model组合判断新增或覆盖）
     *
     * @param workFirstpageLayout 首页个人配置
     * @return 结果
     */
    @Override
    @Transactional
    public boolean saveUserLayout(WorkFirstpageLayout workFirstpageLayout)
    {
        LambdaQueryWrapper<WorkFirstpageLayout> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkFirstpageLayout::getUserCode, workFirstpageLayout.getUserCode())
                .eq(WorkFirstpageLayout::getModel, workFirstpageLayout.getModel());

        WorkFirstpageLayout existing = workFirstpageLayoutMapper.selectOne(wrapper);

        if (existing != null)
        {
            // 存在相同组合，执行覆盖操作
            workFirstpageLayout.setId(existing.getId());
            workFirstpageLayout.setUpdateTime(DateUtils.getNowDate());
            workFirstpageLayout.setVersion(existing.getVersion());
            return super.updateById(workFirstpageLayout);
        }
        else
        {
            // 不存在，执行新增操作
            workFirstpageLayout.setCreateTime(DateUtils.getNowDate());
            workFirstpageLayout.setIsDeleted("0");
            return super.save(workFirstpageLayout);
        }
    }

    /**
     * 根据用户编码查询首页布局配置（若有多条取第一条）
     *
     * @param userCode 用户编码
     * @return 首页个人配置
     */
    @Slave
    @Override
    public WorkFirstpageLayout selectByUserCode(String userCode)
    {
        LambdaQueryWrapper<WorkFirstpageLayout> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkFirstpageLayout::getUserCode, userCode)
                .eq(WorkFirstpageLayout::getIsDeleted, "0")
                .orderByDesc(WorkFirstpageLayout::getCreateTime)
                .last("limit 1");
        return workFirstpageLayoutMapper.selectOne(wrapper);
    }
}
