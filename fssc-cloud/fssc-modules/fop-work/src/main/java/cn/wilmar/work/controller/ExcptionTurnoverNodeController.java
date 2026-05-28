package cn.wilmar.work.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.service.impl.ExcptionTurnoverNodeServiceImpl;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.log.annotation.FopLog;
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
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import cn.wilmar.work.service.IExcptionTurnoverNodeService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 异常流转节点Controller
 * 
 * @author kongjie
 * @date 2024-08-09
 */
@Api("异常流转节点")
@RestController
@RequestMapping("/ExcptionTurnoverNode")
public class ExcptionTurnoverNodeController extends BaseController
{
    @Autowired
    private ExcptionTurnoverNodeServiceImpl excptionTurnoverNodeService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:ExcptionTurnoverNode:list")
    @GetMapping("/list")
    public TableDataInfo list(ExcptionTurnoverNode excptionTurnoverNode)
    {
        startPage();
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeService.selectExcptionTurnoverNodeList(excptionTurnoverNode);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:ExcptionTurnoverNode:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(excptionTurnoverNodeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:ExcptionTurnoverNode:export")
    @Log(title = "异常流转节点", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ExcptionTurnoverNode excptionTurnoverNode)
    {
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeService.selectExcptionTurnoverNodeList(excptionTurnoverNode);
        ExcelUtil<ExcptionTurnoverNode> util = new ExcelUtil<ExcptionTurnoverNode>(ExcptionTurnoverNode.class);
        util.exportExcel(response, list, "异常流转节点数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:ExcptionTurnoverNode:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(excptionTurnoverNodeService.selectExcptionTurnoverNodeById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:ExcptionTurnoverNode:add")
    @Log(title = "异常流转节点", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ExcptionTurnoverNode excptionTurnoverNode)
    {
        return toAjax(excptionTurnoverNodeService.saveOrUpdate(excptionTurnoverNode));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:ExcptionTurnoverNode:edit")
    @Log(title = "异常流转节点", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ExcptionTurnoverNode excptionTurnoverNode)
    {
        try{
            boolean b = excptionTurnoverNodeService.updateById(excptionTurnoverNode);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:ExcptionTurnoverNode:remove")
    @Log(title = "异常流转节点", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(excptionTurnoverNodeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ExcptionTurnoverNode> util = new ExcelUtil<>(ExcptionTurnoverNode.class);
        util.importTemplateExcel(response, "异常流转节点数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "异常流转节点", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:ExcptionTurnoverNode:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ExcptionTurnoverNode> util = new ExcelUtil<>(ExcptionTurnoverNode.class);
        List<ExcptionTurnoverNode> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = excptionTurnoverNodeService.importExcptionTurnoverNode(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 获取并刷新异常数据
     */
    @FopLog(title = "刷新异常流转节点", businessType = BusinessType.EXPORT)
    @PostMapping("/fetchException")
    public R fetchException(@RequestBody List<Date> dateRangeList){
        Date startDate = null;
        Date endDate = null;
        if (CollUtil.isNotEmpty(dateRangeList)){
            startDate = dateRangeList.getFirst();
            endDate = dateRangeList.getLast();
            List<ExcptionTurnoverNode> exceptionList = new ArrayList<>();

            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene1(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene2(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene3(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene4(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene5(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene6(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene7(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene8(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene9(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene10(startDate,endDate));
            exceptionList.addAll(excptionTurnoverNodeService.fetchExceptionScene11(startDate,endDate));

            excptionTurnoverNodeService.saveBatch(exceptionList);
            return R.ok();
        }
        return R.fail("起止时间不正确");

    }
}
