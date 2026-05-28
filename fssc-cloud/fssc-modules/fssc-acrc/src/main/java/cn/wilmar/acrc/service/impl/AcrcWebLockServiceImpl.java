package cn.wilmar.acrc.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcWebLockConstant;
import cn.wilmar.acrc.service.IAcrcWebLockService;
import cn.wilmar.acrc.util.MatchUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Description: 对账模块前端锁实现类
 * @Author: xinpu
 * @Date: 2024-10-29 14:37
 * @Version: v1.0
 **/
@Service
public class AcrcWebLockServiceImpl implements IAcrcWebLockService {
    private final RedisService redisService;

    @Autowired
    public AcrcWebLockServiceImpl(RedisService redisService) {
        this.redisService = redisService;
    }

    @Override
    public Map<String, String> getBatchWebLock(String batchNo) {
        // 获取锁定人
        Object lockUser = redisService.getCacheObject(MatchUtil.getBatchLockKey(batchNo));
        // 获取加锁时间
        Object lockDate = redisService.getCacheObject(MatchUtil.getBatchLockDateKey(batchNo));
        if (ObjectUtil.isNotNull(lockUser)) {
            Map<String, String> output = new HashMap<>();
            output.put(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_USERNAME, lockUser.toString());
            if (ObjectUtil.isNotNull(lockDate)) {
                output.put(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_DATE, lockDate.toString());
            }
            return output;
        }
        return Collections.emptyMap();
    }

    @Override
    public boolean deleteBatchWebLock(String batchNo) {
        boolean output = true;
        if (StringUtils.isNotEmpty(batchNo)) {
            String batchLockKey = MatchUtil.getBatchLockKey(batchNo);
            String batchLockDateKey = MatchUtil.getBatchLockDateKey(batchNo);
            //  检查并删除 batchLockKey
            if (Boolean.TRUE.equals(redisService.hasKey(batchLockKey))) {
                output = redisService.deleteObject(batchLockKey);
            }
            // 如果 batchLockKey 删除成功，再检查并删除 batchLockDateKey
            if (output && Boolean.TRUE.equals(redisService.hasKey(batchLockDateKey))) {
                output = redisService.deleteObject(batchLockDateKey);
            }
        }
        return output;
    }

    @Override
    public Map<String, String> newOrRestoreBatchWebLock(String batchNo) {
        String batchLockKey = MatchUtil.getBatchLockKey(batchNo);
        String batchLockDateKey = MatchUtil.getBatchLockDateKey(batchNo);
        Map<String, String> output = new HashMap<>();
        String userName = SecurityUtils.getUsername();
        String currentTime = DateUtils.getTime();
        // 前端锁：默认4小时
        redisService.setCacheObject(batchLockKey, userName, AcrcConstant.LOCK_WEB_KEY_LEASE_TIME, TimeUnit.SECONDS);
        // 增加锁定时间
        redisService.setCacheObject(batchLockDateKey, currentTime, AcrcConstant.LOCK_WEB_KEY_LEASE_TIME, TimeUnit.SECONDS);
        output.put(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_USERNAME, userName);
        output.put(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_DATE, currentTime);
        return output;
    }

    @Async
    @Override
    public void deleteLock(String lockKey) {
        if (StringUtils.isNotEmpty(lockKey)) {
            //  检查并删除 batchLockKey
            if (Boolean.TRUE.equals(redisService.hasKey(lockKey))) {
                redisService.deleteObject(lockKey);
            }
        }
    }

    @Override
    public boolean newOrRestoreLock(String lockKey, Long lockTime) {
        if(StringUtils.isEmpty(lockKey)){
            throw new ServiceException("加锁key不能为空！");
        }
        // 加锁：默认1分钟
        if(null == lockTime){
            lockTime = AcrcConstant.LOCK_LEASE_TIME;
        }
        redisService.setCacheObject(lockKey, lockKey, lockTime, TimeUnit.SECONDS);
        return true;
    }

    @Override
    public boolean isLocked(String lockKey) {
        if(StringUtils.isEmpty(lockKey)){
            return false;
        }
        // 获取锁定人
        Object lock = redisService.getCacheObject(lockKey);
        return ObjectUtil.isNotNull(lock);
    }
}