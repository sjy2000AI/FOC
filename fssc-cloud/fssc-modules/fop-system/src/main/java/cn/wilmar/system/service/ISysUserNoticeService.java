package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.SysUserNotice;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 个人公告Service接口
 * 
 * @author lujunda
 * @date 2026-04-14
 */
public interface ISysUserNoticeService extends IService<SysUserNotice>
{

    /**
     * 查询列表
     * 
     * @param sysUserNotice 个人公告
     * @return 个人公告集合
     */
    public List<SysUserNotice> selectSysUserNoticeList(SysUserNotice sysUserNotice);

    /**
     * 新增
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    public boolean insertSysUserNotice(SysUserNotice sysUserNotice);

    /**
     * 修改
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    public boolean updateSysUserNotice(SysUserNotice sysUserNotice);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的个人公告主键集合
     * @return 结果
     */
    public boolean deleteSysUserNoticeByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 个人公告主键
     * @return 结果
     */
    public boolean deleteSysUserNoticeById(String id);

    /**
     * 根据用户编号和公告ID查询已读状态
     *
     * @param userCode 用户编号
     * @param noticeId 公告ID
     * @return 已读状态
     */
    public String selectIsReadByUserCodeAndNoticeId(String userCode, Long noticeId);

    /**
     * 标记公告为已读
     *
     * @param userCode 用户编号
     * @param noticeId 公告ID
     */
    public void markAsRead(String userCode, Long noticeId);
}
