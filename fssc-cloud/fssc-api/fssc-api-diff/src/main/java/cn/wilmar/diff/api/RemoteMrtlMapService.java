package cn.wilmar.diff.api;

import cn.wilmar.diff.api.domain.DiffCfgMrtlMap;
import cn.wilmar.diff.api.factory.RemoteMrtlMapFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description: 对账和差异处理表头外部服务
 * @Author: xinpu
 * @Date: 2023-12-27 09:56
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteMrtlMapService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteMrtlMapFallbackFactory.class)
public interface RemoteMrtlMapService {
    /**
     * @param vkorg  销售组织
     * @param bu     事业部
     * @param kunnr  客户编码
     * @param source 请求源
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.diff.api.domain.DiffCfgMrtlMap>>
     * @Description 根据销售组织，事业部和客户编码查询物料映射清单
     * @Author xinpu
     * @Date 2024-01-24 15:17
     */
    @GetMapping("mrtlMap")
    R<List<DiffCfgMrtlMap>> searchMrtlMap(@RequestParam("vkorg") String vkorg,
                                          @RequestParam("bu") String bu,
                                          @RequestParam("kunnr") String kunnr,
                                          @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
