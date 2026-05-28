package cn.wilmar.train.controller;

import cn.wilmar.train.domain.SendData;
import cn.wilmar.train.domain.TrainOfflineIssue;
import cn.wilmar.train.domain.TrainOfflineIssueInfo;
import cn.wilmar.train.service.ITrainOfflineIssueService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 线下培训发布查询Controller
 *
 * @author ruoyi
 * @date 2023-12-26
 */
@RestController
@RequestMapping("/Offlinerelease")
public class TrainOfflineIssueController extends BaseController
{
    @Autowired
    private ITrainOfflineIssueService trainOfflineIssueService;

    /**
     * 文件上传
     */
    @PostMapping("fileSave")
    public R<?> fileSave (@RequestBody List<TrainOfflineIssueInfo> issueInfos) {
        trainOfflineIssueService.addFile(issueInfos);
        return R.ok();
    }

    /**
     * 文件删除
     */
    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        trainOfflineIssueService.delFile(id);
        return R.ok();
    }

    /**
     * 发布线下培训
     */
    @PostMapping("sendAddr")
    public AjaxResult sendAddr(@RequestBody SendData sendData) {
        trainOfflineIssueService.sendAddr(sendData);
        return success("message");
    }

    /**
     * 查询线下培训发布查询列表
     */
    @RequiresPermissions("train:Offlinerelease:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineIssue trainOfflineIssue)
    {
        startPage();
        List<TrainOfflineIssue> list = trainOfflineIssueService.selectTrainOfflineIssueList(trainOfflineIssue);
        return getDataTable(list);
    }

    /**
     * 导出线下培训发布查询列表
     */
    @RequiresPermissions("train:Offlinerelease:export")
    @Log(title = "线下培训发布查询", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineIssue trainOfflineIssue)
    {
        List<TrainOfflineIssue> list = trainOfflineIssueService.selectTrainOfflineIssueList(trainOfflineIssue);
        ExcelUtil<TrainOfflineIssue> util = new ExcelUtil<TrainOfflineIssue>(TrainOfflineIssue.class);
        util.exportExcel(response, list, "线下培训发布查询数据");
    }

    /**
     * 获取线下培训发布查询详细信息
     */
    @RequiresPermissions("train:Offlinerelease:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainOfflineIssueService.selectTrainOfflineIssueById(id));
    }

    @Log(title = "线下培训发布暂存", businessType = BusinessType.INSERT)
    @PostMapping("/now")
    public AjaxResult addNow(@RequestBody TrainOfflineIssue trainOfflineIssue)
    {
        return toAjax(trainOfflineIssueService.insertTrainOfflineIssueNow(trainOfflineIssue));
    }

    @Log(title = "线下培训 - 发送通知", businessType = BusinessType.INSERT)
    @PostMapping("/sendNotice")
    public AjaxResult sendNotice(@RequestBody TrainOfflineIssue trainOfflineIssue) {
        return toAjax(trainOfflineIssueService.insertTrainOfflineIssueAndNotice(trainOfflineIssue));
    }
    /**
     * 新增线下培训发布查询
     */
    @RequiresPermissions("train:Offlinerelease:add")
    @Log(title = "线下培训发布查询", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineIssue trainOfflineIssue)
    {
        return toAjax(trainOfflineIssueService.insertTrainOfflineIssue(trainOfflineIssue));
    }

    /**
     * 修改线下培训发布查询
     */
    @RequiresPermissions("train:Offlinerelease:edit")
    @Log(title = "线下培训发布查询", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineIssue trainOfflineIssue)
    {
        return toAjax(trainOfflineIssueService.updateTrainOfflineIssue(trainOfflineIssue));
    }

    /**
     * 删除线下培训发布查询
     */
    @RequiresPermissions("train:Offlinerelease:remove")
    @Log(title = "线下培训发布查询", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(trainOfflineIssueService.deleteTrainOfflineIssueByIds(ids));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineIssue> util = new ExcelUtil<>(TrainOfflineIssue.class);
        util.importTemplateExcel(response, "线下培训发布查询数据模板");
    }

    /**
     * 导入线下培训发布查询
     */
    @Log(title = "线下培训发布查询", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:Offlinerelease:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainOfflineIssue> util = new ExcelUtil<>(TrainOfflineIssue.class);
        List<TrainOfflineIssue> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainOfflineIssueService.importTrainOfflineIssue(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 终止线下培训（状态改为5：不可操作）
     */
    @Log(title = "终止线下培训", businessType = BusinessType.UPDATE)
    @PostMapping("/stop/{id}")
    public AjaxResult stopOfflinerelease(@PathVariable("id") String id) {
        TrainOfflineIssue trainOfflineIssue = new TrainOfflineIssue();
        trainOfflineIssue.setId(id);
        // 状态设置为 5
        trainOfflineIssue.setState("5");
        return toAjax(trainOfflineIssueService.updateTrainOfflineIssue(trainOfflineIssue));
    }

    @GetMapping("updateDataList")
    public AjaxResult updateDataList() {
        trainOfflineIssueService.updateDataList();
        return success("计算完成");
    }
}
