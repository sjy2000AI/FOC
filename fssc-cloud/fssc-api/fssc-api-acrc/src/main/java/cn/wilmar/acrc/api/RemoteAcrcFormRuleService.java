package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.factory.RemoteAcrcFormRuleFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.api
 * @description: 智能对账系统配置跨服务调用
 * @author: guofeng5
 * @createAt: 2024-01-15 16:02
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-15 16:02
 * @comments: 智能对账系统配置跨服务调用
 * @version: V1.0
 */
@FeignClient(contextId = "remoteAcrcFormRuleService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteAcrcFormRuleFallbackFactory.class)
public interface RemoteAcrcFormRuleService {
    @GetMapping("/acrcRule/acrcRuleByKey")
    R<AcrcRuleForm> acrcRuleByKey(
            @RequestParam(value = "salesOrg", required = false) String salesOrg,
            @RequestParam(value = "bu", required = false) String bu,
            @RequestParam(value = "customer", required = false) String customer,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/acrcRule/queryRuleBasis")
    R<List<AcrcFormRuleBasis>> queryRuleBasis(
            @RequestBody List<String> salesOrgList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
    @ApiOperation(value = "审批完成时", notes = "审批完成时，按业务单号更新智能对账系统配置数据状态为已完成，同步将数据推送至SAP", httpMethod = "GET")
    @GetMapping("/acrcRule/approveFinish/{businessId}")
    R<String> approveFinish(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                   @PathVariable(value = "businessId") String businessId,
                                   @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
