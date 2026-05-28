package cn.wilmar.train.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.train.domain.TrainOfflineAttendUserScore;
import cn.wilmar.train.service.ITrainOfflineAttendUserScoreService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 培训测试成绩Controller
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Api("培训测试成绩")
@RestController
@RequestMapping("/attendScore")
public class TrainOfflineAttendUserScoreController extends BaseController
{
    @Autowired
    private ITrainOfflineAttendUserScoreService trainOfflineAttendUserScoreService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineAttendUserScore trainOfflineAttendUserScore)
    {
        startPage();
        List<TrainOfflineAttendUserScore> list = trainOfflineAttendUserScoreService.selectTrainOfflineAttendUserScoreList(trainOfflineAttendUserScore);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOfflineAttendUserScoreService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "培训测试成绩", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineAttendUserScore trainOfflineAttendUserScore)
    {
        List<TrainOfflineAttendUserScore> list = trainOfflineAttendUserScoreService.selectTrainOfflineAttendUserScoreList(trainOfflineAttendUserScore);
        ExcelUtil<TrainOfflineAttendUserScore> util = new ExcelUtil<TrainOfflineAttendUserScore>(TrainOfflineAttendUserScore.class);
        util.exportExcel(response, list, "培训测试成绩数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trainOfflineAttendUserScoreService.selectTrainOfflineAttendUserScoreById(id));
    }

    @ApiOperation("新增")
    @Log(title = "培训测试成绩", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineAttendUserScore trainOfflineAttendUserScore)
    {
        return toAjax(trainOfflineAttendUserScoreService.saveOrUpdate(trainOfflineAttendUserScore));
    }

    @ApiOperation("修改")
    @Log(title = "培训测试成绩", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineAttendUserScore trainOfflineAttendUserScore)
    {
        try{
            boolean b = trainOfflineAttendUserScoreService.updateById(trainOfflineAttendUserScore);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "培训测试成绩", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trainOfflineAttendUserScoreService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineAttendUserScore> util = new ExcelUtil<>(TrainOfflineAttendUserScore.class);
        util.importTemplateExcel(response, "培训测试成绩数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "培训测试成绩", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport ,String relatedId) throws Exception
    {
        ExcelUtil<TrainOfflineAttendUserScore> util = new ExcelUtil<>(TrainOfflineAttendUserScore.class);
        List<TrainOfflineAttendUserScore> dataList = util.importExcel(file.getInputStream(),1);
        String operName = FopSecurityUtils.getUsername();
        String message = trainOfflineAttendUserScoreService.importTrainOfflineAttendUserScore(dataList, updateSupport, operName,relatedId);
        return success(message);
    }
}
