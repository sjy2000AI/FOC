package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainMark;
import cn.wilmar.train.service.ITrainMarkService;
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
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 员工积分档案Controller
 * 
 * @author shijunyi
 * @date 2024-05-17
 */
@Api("员工积分档案")
@RestController
@RequestMapping("/mark")
public class TrainMarkController extends BaseController
{
    @Autowired
    private ITrainMarkService trainMarkService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:mark:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainMark trainMark)
    {
        startPage();
        List<TrainMark> list = trainMarkService.selectTrainMarkList(trainMark);
        return getDataTable(list);
    }

    @ApiOperation("查询积分")
    @GetMapping("getMark")
    public AjaxResult getMark()
    {
        String nickName =FopSecurityUtils.getLoginUser().getSysUser().getNickName();
        List<LinkedHashMap<String,Object>> datas = trainMarkService.getMark(nickName);
        return success(datas);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:mark:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainMarkService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:mark:export")
    @FopLog(title = "员工积分档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainMark trainMark)
    {
        List<TrainMark> list = trainMarkService.selectTrainMarkList(trainMark);
        ExcelUtil<TrainMark> util = new ExcelUtil<TrainMark>(TrainMark.class);
        util.exportExcel(response, list, "员工积分档案数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:mark:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainMarkService.selectTrainMarkById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:mark:add")
    @FopLog(title = "员工积分档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainMark trainMark)
    {
        trainMark.setPerson(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(trainMarkService.insertTrainMark(trainMark));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:mark:edit")
    @FopLog(title = "员工积分档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainMark trainMark)
    {
        trainMark.setPerson(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
       return toAjax(trainMarkService.updateTrainMark(trainMark));
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:mark:remove")
    @FopLog(title = "员工积分档案", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(trainMarkService.deleteTrainMarkByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainMark> util = new ExcelUtil<>(TrainMark.class);
        util.importTemplateExcel(response, "员工积分档案数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "员工积分档案", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:mark:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainMark> util = new ExcelUtil<>(TrainMark.class);
        List<TrainMark> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainMarkService.importTrainMark(dataList, updateSupport, operName);
        return success(message);
    }
}
