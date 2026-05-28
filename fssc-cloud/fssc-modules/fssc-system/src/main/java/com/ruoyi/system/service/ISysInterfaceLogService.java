package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.domain.dto.InterfaceLogReportInitDataDto;
import com.ruoyi.system.domain.vo.InterfaceLogReportFilterVo;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_interface_log(接口日志表)】的数据库操作Service
 * @createDate 2024-02-21 16:48:37
 */
public interface ISysInterfaceLogService extends IService<SysInterfaceLog> {
    /**
     * @Description 查询所有接口日志的来源系统ID列表
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-09-14 13:52
     */
    List<String> getTargetSysIdList();

    /**
     * @Description 查询所有接口日志的来源系统ID列表
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-09-14 13:52
     */
    List<String> getSourceSysIdList();

    /**
     * @Description 日志报表初始化数据
     * @return com.ruoyi.system.domain.dto.InterfaceLogReportInitDataDto
     * @Author xinpu
     * @Date 2024-09-29 15:42
     */
    InterfaceLogReportInitDataDto getRptInitData();

    /**
     * @Description 查询日志数据
     * @param input 查询条件
     * @return java.util.List<com.ruoyi.system.api.domain.SysInterfaceLog>
     * @Author xinpu
     * @Date 2024-09-29 15:43
     */
    List<SysInterfaceLog> searchInterfaceLogs(InterfaceLogReportFilterVo input);

    /**
     * @Description 重新推送
     * @param id 日志id
     * @return boolean
     * @Author xinpu
     * @Date 2024-09-29 15:43
     */
    String resend(long id);

    /**
     * @param beforeDate 归档截止日期(格式YYYY-MM-DD)
     * @return int 归档的日志条数
     * @Description 按日期归档日志
     * @Date 2025-07-15
     */
    int archiveByDate(String beforeDate);

}
