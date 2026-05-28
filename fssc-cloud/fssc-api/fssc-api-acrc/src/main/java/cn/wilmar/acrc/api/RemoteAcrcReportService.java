package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.api.factory.RemoteAcrcReportFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(contextId = "remoteAcrcReportService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteAcrcReportFallbackFactory.class)

public interface RemoteAcrcReportService {

    @ApiOperation(value = "按集团或系统查询客户 信息", notes = "按集团或系统查询客户 信息", httpMethod = "GET")
    @GetMapping("/report/customer/queryCustomerByGrpOrSystem")
    R<List<MasterData>> queryCustomerByGrpOrSystem(
            @ApiParam(name = "grp", value = "集团", required = false)
            @RequestParam(value = "grp", required = false) String grp,
            @ApiParam(name = "system", value = "系统编码", required = false)
            @RequestParam(value = "system", required = false) String system,
            @ApiParam(name = "filter", value = "输入的客户代码或者客户名称", required = true)
            @RequestParam(value = "filter") String filter,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "查询对账开票规则中的所有系统", notes = "查询对账开票规则中的所有系统", httpMethod = "GET")
    @GetMapping("/report/system/list")
    R<List<MasterData>> getSystemInfo(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "查询对账开票规则中的所有集团", notes = "查询对账开票规则中的所有集团", httpMethod = "GET")
    @GetMapping("/report/group/list")
    R<List<String>> getGroupInfo(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
