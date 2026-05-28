package cn.wilmar.mdm.controller;

import cn.wilmar.mdm.domain.UploadTargetSwitch;
import cn.wilmar.mdm.domain.dto.TargetSwitchSetRequest;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import cn.wilmar.mdm.service.IUploadTargetSwitchService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 利润目标达成-目标列上传全局开关维护（供管理员配置）
 */
@Api(tags = "利润目标达成-目标上传全局开关")
@RestController
@RequestMapping("/profitTargetUpload/targetSwitch")
public class UploadTargetSwitchController extends BaseController {

    private final IUploadTargetSwitchService targetSwitchService;

    public UploadTargetSwitchController(IUploadTargetSwitchService targetSwitchService) {
        this.targetSwitchService = targetSwitchService;
    }

    /**
     * 查询指定入口的目标列上传开关状态（所有已登录用户可查）。
     * 前端可在进入上传 Tab 时调用，据此决定是否显示目标列说明文案或禁用。
     */
    @ApiOperation("查询目标上传开关状态")
    @GetMapping("/status")
    public R<UploadTargetSwitch> getStatus(
            @ApiParam(value = "上传入口枚举值：ENTERPRISE_BUDGET 或 ENTERPRISE_CAPACITY", required = true)
            @RequestParam String entryType) {
        UploadEntryEnum entry = parseEntry(entryType);
        if (entry == null) {
            return R.fail("不支持的入口类型：" + entryType + "，可选值：ENTERPRISE_BUDGET、ENTERPRISE_CAPACITY");
        }
        return R.ok(targetSwitchService.getSwitch(entry));
    }

    /**
     * 设置指定入口的目标列上传开关（需要权限标识 {@code mdm:profitTarget:targetSwitch:edit}）。
     */
    @ApiOperation("设置目标上传开关（需要权限：mdm:profitTarget:targetSwitch:edit）")
    @RequiresPermissions("mdm:profitTarget:targetSwitch:edit")
    @PutMapping("/set")
    public R<Void> setSwitch(@Valid @RequestBody TargetSwitchSetRequest request) {
        UploadEntryEnum entry = parseEntry(request.getEntryType());
        if (entry == null) {
            return R.fail("不支持的入口类型：" + request.getEntryType() + "，可选值：ENTERPRISE_BUDGET、ENTERPRISE_CAPACITY");
        }
        String operator = SecurityUtils.getUsername();
        if (operator == null || operator.trim().isEmpty()) {
            operator = "";
        }
        targetSwitchService.setSwitch(entry, Boolean.TRUE.equals(request.getEnabled()),
                request.getRemark(), operator);
        return R.ok();
    }

    private UploadEntryEnum parseEntry(String entryType) {
        if (entryType == null || entryType.trim().isEmpty()) {
            return null;
        }
        try {
            UploadEntryEnum e = UploadEntryEnum.valueOf(entryType.trim().toUpperCase());
            if (e == UploadEntryEnum.GROUP_FINANCE) {
                return null;
            }
            return e;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
