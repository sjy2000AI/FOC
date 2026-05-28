package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrEmplBasic;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_basic(IDOC推送的SAP员工的个人信息)】的数据库操作Service
 * @createDate 2024-03-09 11:29:13
 */
public interface IMdmHrEmplBasicService extends IService<MdmHrEmplBasic> {

    /**
     * 新增or更新
     *
     * @param mdmHrEmplBasicList HR员工基本信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/11 11:23
     */
    int saveOrUpdate(List<MdmHrEmplBasic> mdmHrEmplBasicList);

    /**
     * 根据员工工号批量删除
     *
     * @param userIds HR员工工号list
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/19 17:50
     */
    boolean deleteByUserIds(List<String> userIds);

    /**
     * 查询当前时间在有效期内和更新时间大于等于当前时间的员工基础数据
     *
     * @param someday 查询的日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplBasic>
     * @author: zhanliangliang
     * @time: 2024/3/14 14:25
     */
    List<MdmHrEmplBasic> getBySomeday(Date someday);

    /**
     * 根据HR员工工号查询有效期内的员工基础数据
     *
     * @param hrUserIds HR员工工号的集合
     * @param someday   查询的日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplBasic>
     * @author: zhanliangliang
     * @time: 2024/3/14 17:03
     */
    List<MdmHrEmplBasic> getValidUserByHrUserId(List<String> hrUserIds, Date someday);

    /**
     * 根据userId查询大于当前idoc的序列号
     *
     * @param userIds HR员工号
     * @param serial  IDOC序列号
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplBasic>
     * @author: zhanliangliang
     * @time: 2024/4/1 18:22
     */
    List<MdmHrEmplBasic> getSerialByUserIds(List<String> userIds, String serial);
}
