package cn.wilmar.system.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.SysUserNoticeMapper;
import cn.wilmar.system.domain.SysUserNotice;
import cn.wilmar.system.service.ISysUserNoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.transaction.annotation.Transactional;

/**
 * 个人公告Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-14
 */
@Service
public class SysUserNoticeServiceImpl extends ServiceImpl<SysUserNoticeMapper, SysUserNotice> implements ISysUserNoticeService
{
    @Autowired
    private SysUserNoticeMapper sysUserNoticeMapper;

    private static final Logger log = LoggerFactory.getLogger(SysUserNoticeServiceImpl.class);

    /**
     * 查询列表
     * 
     * @param sysUserNotice 个人公告
     * @return 个人公告
     */
    @Slave
    @Override
    public List<SysUserNotice> selectSysUserNoticeList(SysUserNotice sysUserNotice) {
        return sysUserNoticeMapper.selectSysUserNoticeList(sysUserNotice);
    }

    /**
     * 新增
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    @Override
    public boolean insertSysUserNotice(SysUserNotice sysUserNotice) {
        sysUserNotice.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysUserNotice);
    }

    /**
     * 修改
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    @Override
    public boolean updateSysUserNotice(SysUserNotice sysUserNotice)
    {
        sysUserNotice.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysUserNotice);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的个人公告主键
     * @return 结果
     */
    @Override
    public boolean deleteSysUserNoticeByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 个人公告主键
     * @return 结果
     */
    @Override
    public boolean deleteSysUserNoticeById(String id)
    {
        return super.removeById(id);
    }


    /**
     * 根据用户编号和公告ID查询已读状态
     *
     * @param userCode 用户编号
     * @param noticeId 公告ID
     * @return 已读状态
     */
    @Slave
    @Override
    public String selectIsReadByUserCodeAndNoticeId(String userCode, Long noticeId) {
        SysUserNotice sysUserNotice = sysUserNoticeMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserNotice>()
                        .eq(SysUserNotice::getUserCode, userCode)
                        .eq(SysUserNotice::getIsDeleted, "0")
                        .eq(SysUserNotice::getNoticeId, String.valueOf(noticeId))
                        .last("LIMIT 1")
        );
        return sysUserNotice != null ? sysUserNotice.getIsRead() : "0";
    }

    /**
     * 标记公告为已读
     *
     * @param userCode 用户编号
     * @param noticeId 公告ID
     */
    @Transactional
    @Override
    public void markAsRead(String userCode, Long noticeId) {
        LambdaQueryWrapper<SysUserNotice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserNotice::getUserCode, userCode)
                .eq(SysUserNotice::getIsDeleted, "0")
                .eq(SysUserNotice::getNoticeId, String.valueOf(noticeId));

        SysUserNotice existNotice = sysUserNoticeMapper.selectOne(queryWrapper);

        if (existNotice != null) {
            existNotice.setIsRead("1");
            sysUserNoticeMapper.updateById(existNotice);
        } else {
            SysUserNotice newNotice = new SysUserNotice();
            newNotice.setUserCode(userCode);
            newNotice.setNoticeId(String.valueOf(noticeId));
            newNotice.setIsRead("1");
            newNotice.setCreateTime(DateUtils.getNowDate());
            sysUserNoticeMapper.insert(newNotice);
        }
    }

}
