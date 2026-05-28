package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapXkorg;
import com.ruoyi.system.api.factory.RemoteSapXkorgFallbakFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api
 * @InterfaceName: RemoteMdmSapXkorgService
 * @Description: SAP虚拟销售组织服务
 * @Author: yangmingrui
 * @CreateAt: 2024-03-01 15:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-01 15:51
 * @Comments: SAP虚拟销售组织服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteMdmSapXkorgService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteSapXkorgFallbakFactory.class)
public interface RemoteMdmSapXkorgService {

    /**
     * @MethodName: getSapXkorg
     * @Description: 查询SAP虚拟销售组织信息
     * @Author: yangmingrui
     * @Date: 2024/3/1 15:45
     * @param: vkorg
     * @param: kunnr
     * @param: kunwe
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapXkorg>>
     */
    @GetMapping("/mdmSapXkorg/xkorg")
    public R<List<MdmSapXkorg>> getSapXkorg(
            @RequestParam(value = "vkorg", required = false) String vkorg,
            @RequestParam(value = "kunnr", required = false) String kunnr,
            @RequestParam(value = "kunwe", required = false) String kunwe,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source) ;

    /**
     * @MethodName: getAll
     * @Description: 查询全部SAP虚拟销售组织信息
     * @Author: yangmingrui
     * @Date: 2024/3/1 15:46
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapXkorg>>
     */
    @GetMapping("/mdmSapXkorg/xkorgAll")
    public R<List<MdmSapXkorg>> getAll(@RequestHeader(SecurityConstants.FROM_SOURCE) String source) ;
}
