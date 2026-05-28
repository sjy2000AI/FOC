package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.SysUserInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 个人电子档案Mapper接口
 * 
 * @author shijunyi
 * @date 2024-06-17
 */
public interface SysUserInfoMapper extends BaseMapper<SysUserInfo>
{
    /**
     * 查询个人电子档案
     * 
     * @param id 个人电子档案主键
     * @return 个人电子档案
     */
    public SysUserInfo selectSysUserInfoById(String id);

    /**
     * 查询个人电子档案列表
     * 
     * @param sysUserInfo 个人电子档案
     * @return 个人电子档案集合
     */
    public List<SysUserInfo> selectSysUserInfoList(SysUserInfo sysUserInfo);

    /**
     * 新增个人电子档案
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    public int insertSysUserInfo(SysUserInfo sysUserInfo);

    /**
     * 修改个人电子档案
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    public int updateSysUserInfo(SysUserInfo sysUserInfo);

    /**
     * 删除个人电子档案
     * 
     * @param id 个人电子档案主键
     * @return 结果
     */
    public int deleteSysUserInfoById(Long id);

    /**
     * 批量删除个人电子档案
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysUserInfoByIds(Long[] ids);

    void addFile(SysUserInfo userInfo);
}
