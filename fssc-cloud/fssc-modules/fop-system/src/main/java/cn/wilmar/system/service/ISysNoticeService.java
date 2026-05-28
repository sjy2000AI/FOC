package cn.wilmar.system.service;

import cn.wilmar.system.domain.SysNotice;
import cn.wilmar.system.domain.SysNoticeInfo;

import java.util.List;

/**
 * 公告 服务层
 *
 * @author ruoyi
 */
public interface ISysNoticeService
{
    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    public SysNotice selectNoticeById(Long noticeId);

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    public List<SysNotice> selectNoticeList(SysNotice notice);


    /**
     * 查询首页列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    public List<SysNotice> selectNoticeListPage(SysNotice notice);

    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int insertNotice(SysNotice notice);

    /**
     * 新增通知
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int insertMessage(SysNotice notice);

    /**
     * 线下培训消息（notice_type=4），强制状态正常、未读。
     */
    int insertOfflineTrainMessage(SysNotice notice);

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int updateNotice(SysNotice notice);

    /**
     * 删除公告信息
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    public int deleteNoticeById(Long noticeId);

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    public int deleteNoticeByIds(Long[] noticeIds);

    Integer getNumRead();

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    List<SysNotice> selectNoticeListMessage(SysNotice notice);

    void addFile(List<SysNoticeInfo> noticeInfos);

    void delFile(String id);

    void sendAlls(Long[] array);

    /**
     * 查询附件个数
     */
    String getNuns(Long noticeId);

    String getLatestDeptNotice(String myDept);
}
