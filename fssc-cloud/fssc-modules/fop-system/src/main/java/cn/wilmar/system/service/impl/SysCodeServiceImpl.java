package cn.wilmar.system.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.wilmar.system.domain.SysCode;
import cn.wilmar.system.mapper.SysCodeMapper;
import cn.wilmar.system.service.ISysCodeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class SysCodeServiceImpl extends ServiceImpl<SysCodeMapper, SysCode>
        implements ISysCodeService {

    private static final long LOCK_KEY_TIME = 10L;
    private static final long LOCK_WAIT_TIME = 1L;
    private final RedissonClient redissonClient;

    @Autowired
    public SysCodeServiceImpl(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @Override
    public String generateBusinessId(String codePrefix, Long initNumber, Long serialNumber) throws Exception {
        int year = DateUtil.date().year();
        int month = DateUtil.date().monthBaseOne();
        String monthStr = CharSequenceUtil.padPre(month + "", 2, "0");
        //分布式锁处理 防止单号重复生成，根据流水前缀+年份+月份 枷锁
        String lockKey = codePrefix + year + monthStr;
        RLock lock = redissonClient.getLock(lockKey);
        String businessId = "";
        try {
            //尝试获取锁并设置锁的过期时间
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            if (acquired) {
                SysCode syscode = lambdaQuery().eq(SysCode::getCodePrefix, codePrefix)
                        .eq(SysCode::getCodeAnnual, year)
                        .eq(SysCode::getCodeMonth, monthStr).one();
//                SysCode syscode = getOne(
//                        new LambdaQueryWrapper<SysCode>()
//                                .eq(SysCode::getCodePrefix, codePrefix)
//                                .eq(SysCode::getCodeAnnual, year)
//                                .eq(SysCode::getCodeMonth, monthStr)
//                        , true
//                );
                if (null != syscode) {
                    int newCodeSeq = syscode.getCodeSeq() + 1;
                    String seqStr = CharSequenceUtil.padPre(newCodeSeq + "", serialNumber.intValue(), "0");
                    businessId = codePrefix + year + monthStr +  seqStr;
                    syscode.setCodeSeq(newCodeSeq);
                    syscode.setCodeNo(businessId);
                    updateById(syscode);
                } else {
                    syscode = new SysCode();
                    //没有数据则从1开始
                    int codeSeq = initNumber.intValue();
                    String seqStr = CharSequenceUtil.padPre(codeSeq + "", serialNumber.intValue(), "0");
                    businessId = codePrefix + year + monthStr +  seqStr;
                    syscode.setCodePrefix(codePrefix);
                    syscode.setCodeAnnual(year + "");
                    syscode.setCodeMonth(monthStr);
                    syscode.setCodeSeq(codeSeq);
                    syscode.setCodeNo(businessId);
                    save(syscode);
                }
            } else {
                log.error("流程前缀：{}单号生成失败，有其他服务正在生成单号！", codePrefix);
            }
        } catch (Exception e) {
            log.error("流水单号，获取锁失败！", e);
            throw e;
        } finally {
            //释放锁
            lock.unlock();
        }
        return businessId;
    }


}




