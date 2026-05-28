package cn.wilmar.system.service;

import cn.wilmar.system.domain.SysUserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 个人电子档案Service接口
 * 
 * @author shijunyi
 * @date 2024-06-17
 */
public interface ISysUserInfoService extends IService<SysUserInfo>
{
    /**
     * 查询
     * 
     * @param id 个人电子档案主键
     * @return 个人电子档案
     */
    public SysUserInfo selectSysUserInfoById(String id);

    /**
     * 查询列表
     * 
     * @param sysUserInfo 个人电子档案
     * @return 个人电子档案集合
     */
    public List<SysUserInfo> selectSysUserInfoList(SysUserInfo sysUserInfo);

    /**
     * 新增
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    public boolean insertSysUserInfo(SysUserInfo sysUserInfo);

    /**
     * 修改
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    public boolean updateSysUserInfo(SysUserInfo sysUserInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的个人电子档案主键集合
     * @return 结果
     */
    public boolean deleteSysUserInfoByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 个人电子档案主键
     * @return 结果
     */
    public boolean deleteSysUserInfoById(Long id);

    /**
     * 导入
     *
     */
    public String importSysUserInfo(List<SysUserInfo> dataList, boolean updateSupport, String operName);

    void addFile(List<SysUserInfo> userInfos);
}
