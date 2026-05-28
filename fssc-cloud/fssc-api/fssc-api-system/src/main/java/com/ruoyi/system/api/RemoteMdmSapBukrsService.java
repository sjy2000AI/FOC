package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.factory.RemoteMdmSapBukrsFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * SAP公司主数据服务
 *
 * @author guof
 * @createAt: 2024-01-30 20:22
 */
@FeignClient(contextId = "remoteMdmSapBukrsService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmSapBukrsFallbackFactory.class)
public interface RemoteMdmSapBukrsService {
    /**
     * 获取所有公司代码主数据
     *
     * @return
     */
    @GetMapping("/bukrs/list/all")
    R<List<MdmSapBukrs>> getAllCompanies();

    @GetMapping("/bukrs/getFilteredCompanies")
    R<List<MdmSapBukrs>> getFilteredCompanies(@RequestParam("filter") String filter,
                                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 获取所有上线SAP的公司代码
     *
     * @param
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapBukrs>>
     * @author: zhanliangliang
     * @time: 2024/2/6 15:02
     */
    @GetMapping("/bukrs/list/sap-online")
    R<List<MdmSapBukrs>> getSapCompanies();

    /**
     * 根据单个公司代码查询数据
     *
     * @param bukrs 公司代码
     * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.MdmSapBukrs>
     * @author: zhanliangliang
     * @time: 2024/2/6 15:07
     */
    @GetMapping("/bukrs/info/{bukrs}")
    R<MdmSapBukrs> getByBukrs(@PathVariable("bukrs") String bukrs);

}
