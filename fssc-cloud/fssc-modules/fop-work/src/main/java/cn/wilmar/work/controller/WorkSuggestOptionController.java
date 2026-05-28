package cn.wilmar.work.controller;

import cn.wilmar.work.service.IWorkSuggestOptionService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 改善建议下拉选项（原字典 work_event_type、px_kj）
 */
@Api("改善建议-下拉选项")
@RestController
@RequestMapping("/myapply")
public class WorkSuggestOptionController extends BaseController {

    private final IWorkSuggestOptionService workSuggestOptionService;

    public WorkSuggestOptionController(IWorkSuggestOptionService workSuggestOptionService) {
        this.workSuggestOptionService = workSuggestOptionService;
    }

    @ApiOperation("作业标准变更-标准文件名称选项")
    @GetMapping("/jobStdFileOptions")
    public AjaxResult jobStdFileOptions() {
        return success(workSuggestOptionService.listJobStdFileOptions());
    }

    @ApiOperation("培训课件建议-课件名称选项")
    @GetMapping("/coursewareOptions")
    public AjaxResult coursewareOptions() {
        return success(workSuggestOptionService.listCoursewareOptions());
    }
}
