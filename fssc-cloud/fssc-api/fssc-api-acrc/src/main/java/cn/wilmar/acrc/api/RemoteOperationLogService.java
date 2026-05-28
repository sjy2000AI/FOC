package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.AcrcFormOperationLog;
import cn.wilmar.acrc.api.factory.RemoteOperationLogFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api
 * @InterfaceName: RemoteOperationLogService
 * @Description: 操作日志远程调用服务接口
 * @Author: yangmingrui
 * @CreateAt: 2024-03-07 21:14
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-07 21:14
 * @Comments: 操作日志远程调用服务接口
 * @version: V1.0
 */
@FeignClient(contextId = "remoteOperationLogService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteOperationLogFallbackFactory.class)
public interface RemoteOperationLogService {

    /**
     * @MethodName: saveOperationLog
     * @Description: 保存操作日志
     * @Author: yangmingrui
     * @Date: 2024/3/7 21:03
     * @param: operationLog
     * @return: boolean
     */
    @PostMapping("/acrcOperateLog/log")
    R<Boolean> saveOperationLog(@RequestBody AcrcFormOperationLog operationLog,
                                @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getOperationLog
     * @Description: 查询操作日志信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 21:03
     * @param: businessId
     * @param: salesOrg
     * @param: cust
     * @param: bu
     * @return: boolean
     */
    @GetMapping("/acrcOperateLog/log")
    public R<List<AcrcFormOperationLog>> getOperationLog(
            @RequestParam(value = "businessId", required = false) String businessId,
            @RequestParam(value = "salesOrg", required = false) String salesOrg,
            @RequestParam(value = "cust", required = false) String cust,
            @RequestParam(value = "bu", required = false) String bu,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
