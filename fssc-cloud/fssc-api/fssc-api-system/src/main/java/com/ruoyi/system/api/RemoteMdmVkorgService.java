package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSalesOrgnization;
import com.ruoyi.system.api.factory.RemoteMdmVkorgFallbackFactory;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 销售组织主数据服务
 * @author guof
 * @createAt: 2024-01-30 20:22
 */
@FeignClient(contextId = "remoteMdmVkorgService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmVkorgFallbackFactory.class)
public interface RemoteMdmVkorgService {


    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/mdmVkorg/list/all")
    R<List<MdmSalesOrgnization>> listAll();

    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/mdmVkorg/list/{bukrs}")
    R<List<MdmSalesOrgnization>> listByBukrs(
            @ApiParam(name = "bukrs", value = "公司代码", required = true)
            @NotBlank(message = "公司代码不能为空")
            @PathVariable(value = "bukrs") String bukrs);
}
