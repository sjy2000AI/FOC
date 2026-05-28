package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.SysNotice;
import cn.wilmar.system.domain.SysNoticeInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 通知公告表 数据层
 *
 * @author ruoyi
 */
public interface SysNoticeMapper extends BaseMapper<SysNotice>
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
    public List<SysNotice> selectNoticeListByDept(SysNotice notice);
    List<SysNotice> selectNoticeListByUser(SysNotice notice);
    List<SysNotice> selectNoticeListAll(SysNotice notice);
    List<SysNotice> selectNoticeListByPage(SysNotice notice);
    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int insertNotice(SysNotice notice);

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int updateNotice(SysNotice notice);

    /**
     * 批量删除公告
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
    public int deleteNoticeByIds(@Param("noticeIds") Long[] noticeIds);

    String getUserCode(Long userId);

    void updateNoticed(SysNotice notice);

    @Select("select count(1) as num FROM sys_notice where notice_type = '3' and notice_state = '0' and user_code = #{userCode}")
    Integer getNumRead(String userCode);

    void addFile(SysNoticeInfo noticeInfo);

    List<SysNoticeInfo> getFileDatas(Long noticeId1);

    String getNums(Long noticeId);

    void updateTop(SysNotice sysNotice);

    List<SysNotice> selectAll();

    void delFile(String id);

    void del(Long noticeId);

    void sendAlls(Long noticeId);
}
