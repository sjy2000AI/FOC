package cn.wilmar.reimb.controller;

import cn.wilmar.reimb.constant.Constants;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpRespVo;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpResultVo;
import cn.wilmar.reimb.service.ICFCAService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.redis.utils.SysConfigCacheUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhouming
 * @version 1.0
 * @description: cfca相关操作接口
 * @date 2025年2月17日 17:52
 */
@Api(tags = "cfca的相关接口")
@RestController
@RequestMapping("/cfca")
public class CFCAController {

    private final ICFCAService cfcaService;

    private final RedisService redisService;

    @Autowired
    public CFCAController(ICFCAService cfcaService, RedisService redisService) {
        this.cfcaService = cfcaService;
        this.redisService = redisService;
    }

    @ApiOperation(value = "获取串号接口")
    @GetMapping("/wakeup/param")
    @Log(title = "获取CFCA串号")
    public R<WakeUpRespVo> getWakeUpParam(@ApiParam(value = "企微成员ID") @RequestParam("wxUserId") String wxUserId) {
        return cfcaService.getWakeUpParam(wxUserId);
    }

    @ApiOperation(value = "串号核验结果查询结果接口")
    @PostMapping("/wakeup/result")
    @Log(title = "查询CFCA串号核验结果")
    public R<WakeUpRespVo> getWakeUpResult(@RequestBody WakeUpResultVo wakeUpResultVo) {
        return cfcaService.getWakeUpResult(wakeUpResultVo);
    }

    @ApiOperation(value = "获取企微小程序版本")
    @GetMapping("/mini-program/version")
    @Log(title = "获取企微小程序版本")
    public R<String> getMiniProgramVersion() {
        return R.ok(SysConfigCacheUtil.getCacheObject(Constants.CFCA_MINI_PROGRAM_VERSION));
    }

}
