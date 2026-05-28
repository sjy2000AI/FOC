package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainEnrollCertName;
import cn.wilmar.train.service.ITrainEnrollCertNameService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api("报名管理-岗位资质名称维护")
@RestController
@RequestMapping("/enroll/certName")
public class TrainEnrollCertNameController extends BaseController {

    @Resource
    private ITrainEnrollCertNameService service;

    @ApiOperation("列表")
    @RequiresPermissions("train:enroll:certName:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainEnrollCertName ignore) {
        startPage();
        List<TrainEnrollCertName> list = service.listAll();
        return getDataTable(list);
    }

    @ApiOperation("同步字典到本地")
    @RequiresPermissions("train:enroll:certName:sync")
    @PostMapping("/sync")
    public AjaxResult sync() {
        int n = service.syncFromDict();
        return success(n);
    }

    @ApiOperation("新增资质名称（写字典并同步）")
    @RequiresPermissions("train:enroll:certName:add")
    @PostMapping
    public AjaxResult add(@RequestBody TrainEnrollCertName body) {
        return toAjax(service.addCertName(body.getDictLabel()));
    }

    @ApiOperation("改名（写字典并同步）")
    @RequiresPermissions("train:enroll:certName:edit")
    @PutMapping
    public AjaxResult edit(@RequestBody TrainEnrollCertName body) {
        return toAjax(service.renameCertName(body.getDictCode(), body.getDictValue(), body.getDictLabel()));
    }
}

