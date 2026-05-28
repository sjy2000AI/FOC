package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.domain.vo.mdm.MdmHrEmplVO;
import com.ruoyi.system.domain.vo.mdm.MdmHrOrgVO;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC分发的HR主数据服务类
 * @date 2024/3/13 13:31
 */
public interface IMdmHrDataService {

    /**
     * 接口SAP IDOC分发的HR员工信息
     *
     * @param mdmHrEmplVOS
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/13 18:10
     */
    boolean receiveHrEmplData(List<MdmHrEmplVO> mdmHrEmplVOS);

    /**
     * 接收SAP IDOC分发的HR组织信息
     *
     * @param mdmHrOrgVOS
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/13 18:10
     */
    boolean receiveHrOrgData(List<MdmHrOrgVO> mdmHrOrgVOS);

    /**
     * 查询某一天变更过的HR用户信息，提供给JOB调用
     *
     * @param someday 更新日期
     * @return: java.util.List<com.ruoyi.system.api.domain.SysHrUser>
     * @author: zhanliangliang
     * @time: 2024/3/14 16:53
     */
    List<SysHrUser> getUpdatedHrUserData(Date someday);

    /**
     * 查询某一天变更过的HR组织信息，提供给JOB调用
     *
     * @param someday 更新日期
     * @return: java.util.List<com.ruoyi.system.api.domain.SysDept>
     * @author: zhanliangliang
     * @time: 2024/3/17 11:42
     */
    List<SysDept> getUpdatedHrOrgData(Date someday);
}
