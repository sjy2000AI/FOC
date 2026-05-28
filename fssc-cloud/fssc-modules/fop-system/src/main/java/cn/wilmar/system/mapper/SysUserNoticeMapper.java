package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.SysUserNotice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 个人公告Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-14
 */
public interface SysUserNoticeMapper extends BaseMapper<SysUserNotice>
{
    /**
     * 查询个人公告
     * 
     * @param id 个人公告主键
     * @return 个人公告
     */
    public SysUserNotice selectSysUserNoticeById(String id);

    /**
     * 查询个人公告列表
     * 
     * @param sysUserNotice 个人公告
     * @return 个人公告集合
     */
    public List<SysUserNotice> selectSysUserNoticeList(SysUserNotice sysUserNotice);

    /**
     * 新增个人公告
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    public int insertSysUserNotice(SysUserNotice sysUserNotice);

    /**
     * 修改个人公告
     * 
     * @param sysUserNotice 个人公告
     * @return 结果
     */
    public int updateSysUserNotice(SysUserNotice sysUserNotice);

    /**
     * 删除个人公告
     * 
     * @param id 个人公告主键
     * @return 结果
     */
    public int deleteSysUserNoticeById(String id);

    /**
     * 批量删除个人公告
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysUserNoticeByIds(String[] ids);
}
