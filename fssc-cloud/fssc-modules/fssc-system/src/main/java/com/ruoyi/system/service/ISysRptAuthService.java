package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.SysRptAuth;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.domain.dto.GroupedRptAuthDTO;
import com.ruoyi.system.domain.dto.ValidationResult;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_rpt_auth(报表数据权限)】的数据库操作Service
 * @createDate 2024-10-08 16:44:47
 */
public interface ISysRptAuthService extends IService<SysRptAuth> {

    /**
     * 查询所有报表权限配置数据
     *
     * @param
     * @return: java.util.List<com.ruoyi.system.api.domain.SysRptAuth>
     * @author: zhanliangliang
     * @time: 2024/10/8 17:08
     */
    List<SysRptAuth> listAll();

    /**
     * 根据域账号和报表ID查询报表数据权限
     *
     * @param userName 域账号
     * @param reportId 报表ID
     * @return: java.util.List<com.ruoyi.system.api.domain.SysRptAuth>
     * @author: zhanliangliang
     * @time: 2024/10/8 17:19
     */
    List<SysRptAuth> getByReportId(String userName, String reportId);

    /**
     * 新增报表权限配置
     *
     * @param sysRptAuth 配置信息
     * @return 结果
     */
    boolean insertSysRptAuth(SysRptAuth sysRptAuth);

    /**
     * 查询报表列表
     *
     * @return 报表列表
     */
    List<MasterData> getReportList();

    /**
     * 根据域账号和报表ID批量删除权限记录
     * @param userName 域账号
     * @param reportId 报表ID
     * @return 删除的记录数
     */
    int deleteByUserAndReport(String userName, String reportId);

    /**
     * 批量检查公司代码是否重复
     * @param userName 域账号
     * @param reportId 报表ID
     * @param bukrsList 公司代码列表
     * @return 重复的公司代码列表
     */
    List<String> checkBukrsDuplicate(String userName, String reportId, List<String> bukrsList);

    /**
     * 获取分组报表权限列表
     * @param userName 域账号
     * @param reportId 报表ID
     * @param bukrs 公司代码
     * @return 分组报表权限列表
     */
    List<GroupedRptAuthDTO> selectGroupedList(String userName, String reportId, String bukrs);

    /**
     * 导出报表权限列表
     */
    List<SysRptAuth> selectRptAuthList(SysRptAuth rptAuth);

    /**
     * 导入报表权限数据
     */
    String importRptAuth(List<SysRptAuth> list, Boolean isUpdateSupport);

    /**
     * 验证导入数据
     */
    ValidationResult validateImportData(List<SysRptAuth> list);
}
