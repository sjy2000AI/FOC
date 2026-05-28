package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.api.factory.RemoteHrUserFallbackFactory;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * Hr用户服务
 * @author guofeng5
 */
@FeignClient(contextId = "remoteHrUserService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteHrUserFallbackFactory.class)
public interface RemoteHrUserService {
    /**
     * 通过员工编号获取HR员工主数据
     * @param userId
     * @return
     */
    @GetMapping("/hrUser/list/userId/{userId}")
    R<SysHrUser> listByUserId(@PathVariable("userId") String userId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);



    /**
     * 按公司代码加载员工主数据
     * @param bukrs
     * @return: List<SysHrUser>
     * @author: guofeng5
     * @time:2024年1月24日11:07:26
     */
    @GetMapping("/hrUser/list/bukrs")
    R<List<SysHrUser>> listByBukrs(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                   @NotBlank(message = "加载业务员，公司代码不能为空") @RequestParam("bukrs") String bukrs,
                                   @ApiParam(name = "epmInf", value = "员工编号或员工编号")
                                   @RequestParam("epmInf") String epmInf,
                                   @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
