package com.ruoyi.system.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.domain.SysCfgBarcode;
import com.ruoyi.system.mapper.SysCfgBarcodeMapper;
import com.ruoyi.system.service.ISysCfgBarcodeService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author zhanliangliang
 * @description 针对表【sys_cfg_barcode(业务单号生成表)】的数据库操作Service实现
 * @createDate 2024-03-17 16:59:19
 */
@Slf4j
@Service
public class SysCfgBarcodeServiceImpl extends ServiceImpl<SysCfgBarcodeMapper, SysCfgBarcode>
        implements ISysCfgBarcodeService {

    private static final long LOCK_KEY_TIME = 10L;
    private static final long LOCK_WAIT_TIME = 1L;

    private static final int BARCODE_ID_LENGTH = 6;
    private final RedissonClient redissonClient;

    @Autowired
    public SysCfgBarcodeServiceImpl(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @Override
    public String generateBusinessId(String barcodeCompany, String barcodeType) throws Exception {
        int year = DateUtil.date().year();
        int month = DateUtil.date().monthBaseOne();
        String monthStr = CharSequenceUtil.padPre(month + "", 2, "0");
        //分布式锁处理 防止单号重复生成，根据公司代码+流程类型+年份+月份 枷锁
        String lockKey = barcodeCompany + barcodeType + year + monthStr;
        RLock lock = redissonClient.getLock(lockKey);
        String businessId = "";
        try {
            //尝试获取锁并设置锁的过期时间
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            if (acquired) {
                SysCfgBarcode sysCfgBarcode = getOne(
                        new LambdaQueryWrapper<SysCfgBarcode>()
                                .eq(SysCfgBarcode::getBarcodeCompany, barcodeCompany)
                                .eq(SysCfgBarcode::getBarcodeType, barcodeType)
                                .eq(SysCfgBarcode::getBarcodeAnnual, year)
                                .eq(SysCfgBarcode::getBarcodeMonth, monthStr)
                        , false
                );
                if (null != sysCfgBarcode) {
                    int newBarcodeSeq = sysCfgBarcode.getBarcodeSeq() + 1;
                    String seqStr = CharSequenceUtil.padPre(newBarcodeSeq + "", BARCODE_ID_LENGTH, "0");
                    businessId = barcodeCompany + year + monthStr + barcodeType + seqStr;
                    sysCfgBarcode.setBarcodeSeq(newBarcodeSeq);
                    sysCfgBarcode.setBarcodeNo(businessId);
                    updateById(sysCfgBarcode);
                } else {
                    sysCfgBarcode = new SysCfgBarcode();
                    //没有数据则从1开始
                    int barcodeSeq = 1;
                    String seqStr = CharSequenceUtil.padPre(barcodeSeq + "", BARCODE_ID_LENGTH, "0");
                    businessId = barcodeCompany + year + monthStr + barcodeType + seqStr;
                    sysCfgBarcode.setBarcodeCompany(barcodeCompany);
                    sysCfgBarcode.setBarcodeType(barcodeType);
                    sysCfgBarcode.setBarcodeAnnual(year + "");
                    sysCfgBarcode.setBarcodeMonth(monthStr);
                    sysCfgBarcode.setBarcodeSeq(barcodeSeq);
                    sysCfgBarcode.setBarcodeNo(businessId);
                    save(sysCfgBarcode);
                }
            } else {
                log.error("公司代码：{}，流程类型：{}单号生成失败，有其他服务正在生成单号！", barcodeCompany, barcodeType);
            }
        } catch (Exception e) {
            log.error("生产业务单号，获取锁失败！", e);
            throw e;
        } finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return businessId;
    }

}




