package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormOperationLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_operation_log(流程日志表)】的数据库操作Service
 * @createDate 2024-02-28 21:10:34
 */
public interface IAcrcFormOperationLogService extends IService<AcrcFormOperationLog> {

    /**
     * @MethodName: queryOperationLog
     * @Description: 查询操作日志
     * @Author: yangmingrui
     * @Date: 2024/2/28 21:26
     * @param: filter 过滤
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormOperationLog>
     */
    List<AcrcFormOperationLog> queryOperationLog(AcrcFormOperationLog filter);

    /**
     * @Description 保存匹配日志
     * @param opLog 业务单号 操作日志
     * @return void
     * @Author xinpu
     * @Date 2024-08-14 15:39
     */
    void saveAcctLog(AcrcFormOperationLog opLog);

    /**
     * @Description 保存日志
     * @param msg 消息
     * @param businessId 业务单号
     * @param batchNo 批次号
     * @param procType 流程类型
     * @param procTypeTxt 流程类型描述
     * @param msgType 消息类型
     */
    void saveLogs(String msg, String businessId, String batchNo, String procType, String procTypeTxt, String msgType);

    /**
     * @MethodName: asyncSaveLog
     * @Description: 异步方式保存日志
     * @Author: yangmingrui
     * @Date: 2025/1/9 13:31
     * @param: opLog
     */
    void asyncSaveLog(AcrcFormOperationLog opLog);

    /**
     * 查询操作日志列表
     * @param businessId 业务单号
     * @param batchNo 批次号
     * @return 数据列表
     */
    List<AcrcFormOperationLog> selectLogList(String businessId, String batchNo);
}
