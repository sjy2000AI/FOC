package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrEmplStatus;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_status(IDOC推送的SAP员工入离调转信息)】的数据库操作Service
 * @createDate 2024-03-09 11:29:13
 */
public interface IMdmHrEmplStatusService extends IService<MdmHrEmplStatus> {

    /**
     * 批量新增or更新HR员工的入离调转信息
     *
     * @param mdmHrEmplStatusList HR员工的入离调转信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/12 13:32
     */
    int saveOrUpdate(List<MdmHrEmplStatus> mdmHrEmplStatusList);

    /**
     * 查询当前时间在有效期内和更新时间大于等于当前时间的员工入离调转数据
     *
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplStatus>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:32
     */
    List<MdmHrEmplStatus> getBySomeday(Date someday);

    /**
     * 根据HR员工工号查询有效期内的员工入离调转数据
     *
     * @param hrUserIds HR员工工号的集合
     * @param someday   查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplStatus>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:33
     */
    List<MdmHrEmplStatus> getValidUserByHrUserId(List<String> hrUserIds, Date someday);

    /**
     * 根据HR员工号批量删除员工入离调转信息
     *
     * @param userIds
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/19 18:37
     */
    boolean deleteByUserIds(List<String> userIds);

    /**
     * 根据userId查询大于当前idoc的序列号
     *
     * @param userIds HR员工号
     * @param serial  IDOC序列号
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplStatus>
     * @author: zhanliangliang
     * @time: 2024/4/2 10:58
     */
    List<MdmHrEmplStatus> getSerialByUserIds(List<String> userIds, String serial);
}
