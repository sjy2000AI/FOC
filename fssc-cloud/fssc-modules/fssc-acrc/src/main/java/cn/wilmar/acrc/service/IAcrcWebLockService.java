package cn.wilmar.acrc.service;

import java.util.Map;

/**
 * @Description: 前端锁服务
 * @Author: xinpu
 * @Date: 2024-10-29 14:30
 * @Version: v1.0
 **/
public interface IAcrcWebLockService {
    /**
     * @Description 获取对账前端锁
     * @param batchNo 对账批次号
     * @return java.util.Date 前端锁有效期
     * @Author xinpu
     * @Date 2024-10-29 14:34
     */
    Map<String, String> getBatchWebLock(String batchNo);

    /**
     * @Description 删除对账前端锁
     * @param batchNo 对账批次号
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-10-29 14:35
     */
    boolean deleteBatchWebLock(String batchNo);

    /**
     * @Description 新增或重置对账前端锁
     * @param batchNo 对账批次号
     * @return java.util.Date 前端锁有效期
     * @Author xinpu
     * @Date 2024-10-29 14:35
     */
    Map<String, String> newOrRestoreBatchWebLock(String batchNo);

    /**
     * @MethodName: deleteLock
     * @Description: 删除锁
     * @Author: yangmingrui
     * @Date: 2026/1/25 10:45
     * @param: lockKey
     * @return: boolean
     */
    void deleteLock(String lockKey);

    /**
     * @MethodName: newOrRestoreLock
     * @Description: 新增或重置对账前端锁
     * @Author: yangmingrui
     * @Date: 2026/1/25 10:47
     * @param: lockKey
     * @return: boolean
     */
    boolean newOrRestoreLock(String lockKey, Long lockTime);

    /**
     * @MethodName: isLocked
     * @Description: 判断是否加锁
     * @Author: yangmingrui
     * @Date: 2026/1/25 10:52
     * @param: lockKey
     * @return: boolean
     */
    boolean isLocked(String lockKey);
}