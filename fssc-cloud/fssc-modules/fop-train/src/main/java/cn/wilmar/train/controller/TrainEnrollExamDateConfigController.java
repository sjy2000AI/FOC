package cn.wilmar.train.controller;

import cn.wilmar.train.service.ITrainEnrollExamDateConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Api("报名管理-考试日期配置")
@RestController
@RequestMapping("/enroll/examDateConfig")
public class TrainEnrollExamDateConfigController extends BaseController {

    @Resource
    private ITrainEnrollExamDateConfigService service;

    @ApiOperation("获取配置")
    @GetMapping
    public AjaxResult get() {
        return success(service.getConfigView());
    }

    @ApiOperation("保存配置")
    @PostMapping
    public AjaxResult save(@RequestBody Map<String, Object> body) {
        service.saveConfig(body);
        return success();
    }
}

