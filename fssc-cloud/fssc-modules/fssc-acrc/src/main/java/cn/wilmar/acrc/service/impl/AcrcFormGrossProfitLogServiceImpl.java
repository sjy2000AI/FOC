package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcFormGrossProfitLog;
import cn.wilmar.acrc.mapper.AcrcFormGrossProfitLogMapper;
import cn.wilmar.acrc.service.IAcrcFormGrossProfitLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_gross_profit_log(营销毛利占用记录表)】的数据库操作Service实现
 * @createDate 2025-08-19 14:04:38
 */
@Service
public class AcrcFormGrossProfitLogServiceImpl extends ServiceImpl<AcrcFormGrossProfitLogMapper, AcrcFormGrossProfitLog>
        implements IAcrcFormGrossProfitLogService {

    @Override
    public boolean deleteByBatchNo(String batchNo) {
        return this.lambdaUpdate()
                .set(AcrcFormGrossProfitLog::getStatus, CommonConstants.DELETED)
                .eq(AcrcFormGrossProfitLog::getBatchNo, batchNo)
                .update();
    }

    @Override
    public boolean deleteByBizId(String bizId) {
        return this.lambdaUpdate()
                .set(AcrcFormGrossProfitLog::getStatus, CommonConstants.DELETED)
                .eq(AcrcFormGrossProfitLog::getBusinessId, bizId)
                .update();
    }

    @Override
    public boolean saveOrUpdateByUk(AcrcFormGrossProfitLog entity) {
        return getBaseMapper().saveOrUpdate(entity);
    }

    @Slave
    @Override
    public BigDecimal sumGrossProfit(AcrcFormGrossProfitLog entity) {
        return getBaseMapper().sumGrossProfit(entity);
    }
}




