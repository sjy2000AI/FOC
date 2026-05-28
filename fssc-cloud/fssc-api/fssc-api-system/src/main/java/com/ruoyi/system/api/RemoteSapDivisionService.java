package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapDivision;
import com.ruoyi.system.api.factory.RemoteSapDivisionFallbakFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api
 * @InterfaceName: RemoteSapDivisionService
 * @Description: SAP产品组服务
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 18:00
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 18:00
 * @Comments: SAP产品组服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteSapDivisionService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteSapDivisionFallbakFactory.class)
public interface RemoteSapDivisionService {

    /**
     * @MethodName: getSapDivision
     * @Description: 查询SAP产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 18:01
     * @param: spart
     * @param: vtext
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDivision>>
     */
    @GetMapping("/mdmSapDivision/division")
    R<List<MdmSapDivision>> getSapDivision(
            @RequestParam(value = "spart", required = false) String spart,
            @RequestParam(value = "vtext", required = false) String vtext,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getAll
     * @Description: 查询全部SAP产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:14
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDivision>>
     */
    @GetMapping("/mdmSapDivision/divisionAll")
    R<List<MdmSapDivision>> getAll(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
