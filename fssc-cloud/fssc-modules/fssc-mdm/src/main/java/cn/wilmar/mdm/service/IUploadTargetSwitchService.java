package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.UploadTargetSwitch;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;

/**
 * 利润目标达成上传 - 目标列上传全局开关。
 * 按入口控制是否允许所有用户填写目标列（利润目标/年度目标）；开关关闭时任何人上传含目标列的数据均整单报错。
 */
public interface IUploadTargetSwitchService {

    /**
     * 判断指定入口的目标列上传开关是否开启（全局，不区分用户）。
     * 上传流程中调用：若为 false 且用户填写了目标列，应整单报错。
     *
     * @param username 上传用户（保留参数，当前实现为全局开关，此参数仅用于日志）
     * @param entry    上传入口（仅 ENTERPRISE_BUDGET / ENTERPRISE_CAPACITY 有目标列）
     * @return true-允许；false-禁止（或入口不涉及目标列时返回 true）
     */
    boolean canUploadTarget(String username, UploadEntryEnum entry);

    /**
     * 查询指定入口的目标列上传开关状态。
     * 若数据库中无记录，默认返回关闭（false）。
     *
     * @param entry 上传入口枚举
     */
    UploadTargetSwitch getSwitch(UploadEntryEnum entry);

    /**
     * 设置指定入口的目标列上传开关（upsert），并记录操作者。
     *
     * @param entry    上传入口枚举
     * @param enabled  true-开启，false-关闭
     * @param remark   备注（可为 null）
     * @param operator 当前操作人（域账号）
     */
    void setSwitch(UploadEntryEnum entry, boolean enabled, String remark, String operator);
}
