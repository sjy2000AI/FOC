package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainTutor;
import cn.wilmar.train.service.ITrainTutorService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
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
 * 带教管理Controller
 *
 * @author shijunyi
 * @date 2024-02-03
 */
@Api("带教管理")
@RestController
@RequestMapping("/TrainTutor")
public class TrainTutorController extends BaseController
{
    @Autowired
    private ITrainTutorService trainTutorService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:TrainTutor:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainTutor trainTutor)
    {
        startPage();
        List<TrainTutor> list = trainTutorService.selectTrainTutorList(trainTutor);
        return getDataTable(list);
    }

    @ApiOperation("导出列表")
    @RequiresPermissions("train:TrainTutor:export")
    @FopLog(title = "带教管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainTutor trainTutor)
    {
        List<TrainTutor> list = trainTutorService.selectTrainTutorList(trainTutor);
        ExcelUtil<TrainTutor> util = new ExcelUtil<TrainTutor>(TrainTutor.class);
        util.exportExcel(response, list, "带教管理数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:TrainTutor:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trainTutorService.selectTrainTutorById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:TrainTutor:add")
    @FopLog(title = "带教管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainTutor trainTutor)
    {
        return toAjax(trainTutorService.saveOrUpdate(trainTutor));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:TrainTutor:edit")
    @FopLog(title = "带教管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainTutor trainTutor)
    {
        try{
            boolean b = trainTutorService.saveOrUpdate(trainTutor);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:TrainTutor:remove")
    @FopLog(title = "带教管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trainTutorService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainTutor> util = new ExcelUtil<>(TrainTutor.class);
        util.importTemplateExcel(response, "带教管理数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "带教管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:TrainTutor:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainTutor> util = new ExcelUtil<>(TrainTutor.class);
        List<TrainTutor> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainTutorService.importTrainTutor(dataList, updateSupport, operName);
        return success(message);
    }
}
