package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainEnrollRegister;
import cn.wilmar.train.service.ITrainEnrollRegisterService;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 岗位资质报名记录
 */
@Api("报名管理-岗位资质报名记录")
@RestController
@RequestMapping("/enroll/register")
public class TrainEnrollRegisterController extends BaseController {

    @Resource
    private ITrainEnrollRegisterService service;

    @ApiOperation("报名记录列表")
    @RequiresPermissions("train:enroll:register:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainEnrollRegister query) {
        normalizeQuery(query);
        startPage();
        List<TrainEnrollRegister> list = service.selectList(query);
        return getDataTable(list);
    }

    @ApiOperation("提交报名")
    @FopLog(title = "岗位资质报名", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainEnrollRegister body) {
        return toAjax(service.insertRegister(body));
    }

    @ApiOperation("导出报名记录")
    @RequiresPermissions("train:enroll:register:export")
    @FopLog(title = "岗位资质报名记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainEnrollRegister query) throws IOException {
        normalizeQuery(query);
        List<TrainEnrollRegister> list = service.selectList(query);
        ExcelUtil<TrainEnrollRegister> util = new ExcelUtil<>(TrainEnrollRegister.class);
        util.exportExcel(response, list, "岗位资质报名记录");
    }

    private void normalizeQuery(TrainEnrollRegister query) {
        if (query == null) {
            return;
        }
        if (StringUtils.isNotEmpty(query.getDeptList())) {
            query.setDeptList(query.getDeptList().replace("，", ","));
        }
    }
}
