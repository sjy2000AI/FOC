package com.ruoyi.system.controller;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.domain.SysUserGuideModule;
import com.ruoyi.system.domain.SysUserGuideProgress;
import com.ruoyi.system.service.ISysUserGuideModuleService;
import com.ruoyi.system.service.ISysUserGuideProgressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 新手指引控制器
 * @date 2025/4/17 20:07
 */
@Api(tags = "移动端新手指引")
@RestController
@RequestMapping("/user-guide")
public class SysUserGuideController extends BaseController {

    private final ISysUserGuideProgressService sysUserGuideProgressService;

    private final ISysUserGuideModuleService sysUserGuideModuleService;

    @Autowired
    public SysUserGuideController(ISysUserGuideProgressService sysUserGuideProgressService, ISysUserGuideModuleService sysUserGuideModuleService) {
        this.sysUserGuideProgressService = sysUserGuideProgressService;
        this.sysUserGuideModuleService = sysUserGuideModuleService;
    }

    @ApiOperation(value = "获取用户的新手指引信息")
    @GetMapping("/info")
    public R<List<SysUserGuideModule>> getUserGuideInfo() {
        String userName = SecurityUtils.getUsername();
        //根据用户获取已经浏览过的指引信息
        List<SysUserGuideProgress> sysUserGuideModules = sysUserGuideProgressService.getUserGuideProgress(userName);
        //获取所有的用户指引信息
        List<SysUserGuideModule> userGuideModules = sysUserGuideModuleService.list();
        //获取用户没有浏览过的指引信息
        userGuideModules.removeIf(
                sysUserGuideModule ->
                        sysUserGuideModules.stream().anyMatch(
                                sysUserGuideProgress -> sysUserGuideProgress.getModuleId().equals(sysUserGuideModule.getId())
                        )
        );
        return R.ok(userGuideModules);
    }

    @ApiOperation(value = "用户完成新手指引")
    @PostMapping("/complete/{moduleId}")
    public R<Void> completeUserGuide(@PathVariable("moduleId") Long moduleId) {
        //更新用户指引信息
        sysUserGuideProgressService.save(
                SysUserGuideProgress.builder()
                        .userId(SecurityUtils.getUsername())
                        .moduleId(moduleId)
                        .currentStepId(0L)
                        .completed(Integer.valueOf(CommonConstants.COMM_ENABLED_Y))
                        .completeTime(new Date())
                        .build()
        );
        return R.ok();
    }
}
