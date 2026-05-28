package cn.wilmar.train.controller;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineIssueSub;
import cn.wilmar.train.service.ITrainOfflineIssueService;
import cn.wilmar.train.service.ITrainOfflineIssueSubService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 我的培训通知Controller
 *
 * @author shijunyi
 * @date 2024-07-15
 */
@Api("我的培训通知")
@RestController
@RequestMapping("/IssueSub")
public class TrainOfflineIssueSubController extends BaseController
{
    @Autowired
    private ITrainOfflineIssueSubService trainOfflineIssueSubService;

    @Autowired
    private ITrainOfflineIssueService trainOfflineIssueService;
    @ApiOperation("查询列表")
    @RequiresPermissions("train:IssueSub:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineIssueSub trainOfflineIssueSub)
    {
        startPage();
        List<TrainOfflineIssueSub> list = trainOfflineIssueSubService.selectTrainOfflineIssueSubList(trainOfflineIssueSub);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:IssueSub:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOfflineIssueSubService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:IssueSub:export")
    @Log(title = "我的培训通知", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineIssueSub trainOfflineIssueSub)
    {
        List<TrainOfflineIssueSub> list = trainOfflineIssueSubService.selectTrainOfflineIssueSubList(trainOfflineIssueSub);
        ExcelUtil<TrainOfflineIssueSub> util = new ExcelUtil<TrainOfflineIssueSub>(TrainOfflineIssueSub.class);
        util.exportExcel(response, list, "我的培训通知数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:IssueSub:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainOfflineIssueSubService.selectTrainOfflineIssueSubById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:IssueSub:add")
    @Log(title = "我的培训通知", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineIssueSub trainOfflineIssueSub)
    {
        return toAjax(trainOfflineIssueSubService.saveOrUpdate(trainOfflineIssueSub));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:IssueSub:edit")
    @Log(title = "我的培训通知", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineIssueSub trainOfflineIssueSub)
    {
        try{
            boolean b = trainOfflineIssueSubService.updateById(trainOfflineIssueSub);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:IssueSub:remove")
    @Log(title = "我的培训通知", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(trainOfflineIssueSubService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineIssueSub> util = new ExcelUtil<>(TrainOfflineIssueSub.class);
        util.importTemplateExcel(response, "我的培训通知数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "我的培训通知", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:IssueSub:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainOfflineIssueSub> util = new ExcelUtil<>(TrainOfflineIssueSub.class);
        List<TrainOfflineIssueSub> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainOfflineIssueSubService.importTrainOfflineIssueSub(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 参与培训
     */
    @RequiresPermissions("train:IssueSub:sendDate")
    @PostMapping("sendDate")
    public AjaxResult sendDate(@RequestBody SendDate sendDate) {
        trainOfflineIssueSubService.sendDate(sendDate);
        return success("message");
    }

}
