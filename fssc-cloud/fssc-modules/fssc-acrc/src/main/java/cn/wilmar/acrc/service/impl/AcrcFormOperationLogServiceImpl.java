package cn.wilmar.acrc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.api.domain.AcrcFormOperationLog;
import cn.wilmar.acrc.mapper.AcrcFormOperationLogMapper;
import cn.wilmar.acrc.service.IAcrcFormOperationLogService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_operation_log(流程日志表)】的数据库操作Service实现
* @createDate 2024-02-28 21:10:34
*/
@Service
@Slf4j
public class AcrcFormOperationLogServiceImpl extends ServiceImpl<AcrcFormOperationLogMapper, AcrcFormOperationLog>
    implements IAcrcFormOperationLogService {

    public static final int DEFAULT_MESSAGE_SIZE = 1500;
    @Autowired
    private AcrcFormOperationLogMapper operationLogMapper;

    @Override
    @Slave
    public List<AcrcFormOperationLog> queryOperationLog(AcrcFormOperationLog filter) {
        String businessId = filter.getBusinessId();
        String salesOrg = filter.getSalesOrg();
        String cust = filter.getCustomer();
        String bu = filter.getBu();
        return operationLogMapper.selectList(
                new LambdaQueryWrapper<AcrcFormOperationLog>()
                        .eq(StringUtils.isNotEmpty(businessId), AcrcFormOperationLog::getBusinessId, businessId)
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormOperationLog::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(cust), AcrcFormOperationLog::getCustomer, cust)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormOperationLog::getBu, bu)
                        .orderByDesc(AcrcFormOperationLog::getCreateTime)
        );
    }

    @Override
    @Async
    public void saveAcctLog(AcrcFormOperationLog opLog) {
        String msg = opLog.getMessage();
        if (StringUtils.isNotEmpty(msg) && msg.length() > DEFAULT_MESSAGE_SIZE) {
            msg = msg.substring(0, DEFAULT_MESSAGE_SIZE);
            opLog.setMessage(msg);
        }
        BatchFormUtils.saveOperationLog(opLog);
    }

    @Override
    @Async
    public void saveLogs(String msg, String businessId, String batchNo, String procType, String procTypeTxt, String msgType) {
        log.info("异步保存acrc日志，消息: " + msg);
        //默认删除10天前的日志
        operationLogMapper.delete(new LambdaUpdateWrapper<AcrcFormOperationLog>()
                .eq(AcrcFormOperationLog::getProcType, procType)
                .le(AcrcFormOperationLog::getCreateTime, DateUtil.offsetDay(DateUtil.date(), -10)));
        //保存记账、清账保存日志
        AcrcFormOperationLog log = new AcrcFormOperationLog();
        log.setProcType(procType);
        log.setProcTypeTxt(procTypeTxt);
        log.setBusinessId(businessId);
        log.setBatchNo(batchNo);
        log.setMessage(StringUtils.substring(msg, 0, 1490));
        log.setOperateType("startProc");
        log.setMsgType(msgType);
        BatchFormUtils.saveOperationLog(log);
    }

    @Async
    @Override
    public void asyncSaveLog(AcrcFormOperationLog opLog) {
        super.save(opLog);
    }

    @Slave
    @Override
    public List<AcrcFormOperationLog> selectLogList(String businessId, String batchNo) {
        LambdaQueryWrapper<AcrcFormOperationLog> qw = new LambdaQueryWrapper<>();
        qw.eq(StringUtils.isNotEmpty(businessId), AcrcFormOperationLog::getBusinessId, businessId)
                .eq(StringUtils.isNotEmpty(batchNo), AcrcFormOperationLog::getBatchNo, batchNo)
                .orderByDesc(AcrcFormOperationLog::getCreateTime);
        return baseMapper.selectList(qw);
    }
}




