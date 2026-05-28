package cn.wilmar.work.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.service.IFlawpendingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.FlawpendingInfo;
import cn.wilmar.work.service.IFlawpendingInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵分析信息Controller
 * 
 * @author lujunda
 * @date 2025-05-21
 */
@Api("瑕疵分析信息")
@RestController
@RequestMapping("/flawpendingInfo")
public class FlawpendingInfoController extends BaseController
{
    @Autowired
    private IFlawpendingInfoService flawpendingInfoService;

    @Autowired
    private IFlawpendingService flawpendingService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingInfo flawpendingInfo)
    {
        startPage();
        List<FlawpendingInfo> list = flawpendingInfoService.selectFlawpendingInfoList(flawpendingInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingInfoService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "瑕疵分析信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingInfo flawpendingInfo)
    {
        List<FlawpendingInfo> list = flawpendingInfoService.selectFlawpendingInfoList(flawpendingInfo);
        ExcelUtil<FlawpendingInfo> util = new ExcelUtil<FlawpendingInfo>(FlawpendingInfo.class);
        util.exportExcel(response, list, "瑕疵分析信息数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingInfoService.selectFlawpendingInfoById(id));
    }

    @ApiOperation("新增")
    @Log(title = "瑕疵分析信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingInfo flawpendingInfo)
    {
        return toAjax(flawpendingInfoService.saveOrUpdate(flawpendingInfo));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵分析信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingInfo flawpendingInfo)
    {
        try{
            boolean b = flawpendingInfoService.updateById(flawpendingInfo);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵分析信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingInfo> util = new ExcelUtil<>(FlawpendingInfo.class);
        util.importTemplateExcel(response, "瑕疵分析信息数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵分析信息", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingInfo> util = new ExcelUtil<>(FlawpendingInfo.class);
        List<FlawpendingInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingInfoService.importFlawpendingInfo(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据流程编号查询瑕疵分析信息")
    @GetMapping("/processNumber/{processNumber}")
    public AjaxResult getInfoByProcessNumber(@PathVariable("processNumber") String processNumber)
    {
        List<FlawpendingInfo> infoList = flawpendingInfoService.getFlawpendingInfoByProcessNumber(processNumber);
        if (infoList != null && !infoList.isEmpty()) {
            return success(infoList);
        } else {
            return success();
        }
    }

    @ApiOperation("根据流程编号获取第一条瑕疵分析信息的单据类型")
    @GetMapping("/processNumber/{processNumber}/firstDocumentType")
    public AjaxResult getFirstDocumentTypeByProcessNumber(@PathVariable("processNumber") String processNumber) {
        String documentType = flawpendingInfoService.getFirstDocumentTypeByProcessNumber(processNumber);
        return success(documentType);
    }

    @ApiOperation("根据瑕疵问题大类和业务类型列表查询瑕疵数据")
    @GetMapping("/getFlawList")
    public AjaxResult getFlawList(FlawpendingInfo flawpendingInfo) {
        // 从flawpendingInfo中提取参数
        String loopIssueMajorType = flawpendingInfo.getLoopIssueMajorType();
        List<String> chart2BusinessTypes = flawpendingInfo.getChart2BusinessTypes();
        String documentType = flawpendingInfo.getDocumentType();
        // 先查询符合条件的瑕疵分析信息
        List<FlawpendingInfo> flawpendingInfoList = flawpendingInfoService.selectFlawpendingInfo(loopIssueMajorType, chart2BusinessTypes, documentType);

        // 获取去重后的流程编号列表
        List<String> processNumbers = flawpendingInfoList.stream()
                .map(FlawpendingInfo::getProcessNumber)
                .distinct()
                .collect(Collectors.toList());

        return success(processNumbers);
    }

}
