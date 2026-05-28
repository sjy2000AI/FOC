package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.factory.RemoteSapDataFallbackFactory;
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

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api
 * @InterfaceName: RemoteSapDataService
 * @Description: 对账批次我司数据外部服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-23 10:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-23 10:09
 * @Comments: 提供对账批次我司数据跨服务调用方法
 * @version: V1.0
 */
@FeignClient(contextId = "remoteSapDataService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteSapDataFallbackFactory.class)
public interface RemoteSapDataService {

    @ApiOperation(value = "查询SAP基础信息", notes = "根据filter查询SAP基础信息即待对账信息", httpMethod = "GET")
    @GetMapping("/acrcSapData/basisData")
    R<List<AcrcFormSapData>> querySapBasisData(
            @ApiParam(value = "对账批次号") @RequestParam(value = "batchNo", required = false) String batchNo,
            @ApiParam(value = "销售组织") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "客户") @RequestParam(value = "kunnr", required = false) String kunnr,
            @ApiParam(value = "事业部") @RequestParam(value = "bu", required = false) String bu,
            @ApiParam(value = "是否判断PGI日期") @RequestParam(value = "judgePgiDate", required = false) int judgePgiDate,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
