package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.acrc.api.domain.MasterData;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.spilitConfigAr;
import cn.wilmar.work.service.IspilitConfigArService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * AR单据分单规则配置Controller
 * 
 * @author lujunda
 * @date 2026-02-12
 */
@Api("AR单据分单规则配置")
@RestController
@RequestMapping("/spilitConfigAr")
public class spilitConfigArController extends BaseController
{
    @Autowired
    private IspilitConfigArService spilitConfigArService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:spilitConfigAr:list")
    @GetMapping("/list")
    public TableDataInfo list(spilitConfigAr spilitConfigAr)
    {
        startPage();
        List<spilitConfigAr> list = spilitConfigArService.selectspilitConfigArList(spilitConfigAr);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:spilitConfigAr:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(spilitConfigArService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:spilitConfigAr:export")
    @Log(title = "AR单据分单规则配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, spilitConfigAr spilitConfigAr)
    {
        List<spilitConfigAr> list = spilitConfigArService.selectspilitConfigArList(spilitConfigAr);
        ExcelUtil<spilitConfigAr> util = new ExcelUtil<spilitConfigAr>(spilitConfigAr.class);
        util.exportExcel(response, list, "AR单据分单规则配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:spilitConfigAr:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(spilitConfigArService.selectspilitConfigArById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:spilitConfigAr:add")
    @Log(title = "AR单据分单规则配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody spilitConfigAr spilitConfigAr)
    {
        // 2. 校验是否已存在相同的数据项（集团 + 系统代码 + 客户代码）
        boolean isDuplicate = spilitConfigArService.validateDuplicate(spilitConfigAr);
        if (!isDuplicate) {
            return error("新增失败，该集团、系统代码和客户代码的组合已存在，请勿重复添加");
        }
        return toAjax(spilitConfigArService.saveOrUpdate(spilitConfigAr));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:spilitConfigAr:edit")
    @Log(title = "AR单据分单规则配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody spilitConfigAr spilitConfigAr)
    {
        try{
            boolean isDuplicate = spilitConfigArService.validateDuplicate(spilitConfigAr);
            if (!isDuplicate) {
                return error("修改失败，该集团、系统代码和客户代码的组合已存在，请勿重复修改");
            }

            boolean b = spilitConfigArService.updateById(spilitConfigAr);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:spilitConfigAr:remove")
    @Log(title = "AR单据分单规则配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(spilitConfigArService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<spilitConfigAr> util = new ExcelUtil<>(spilitConfigAr.class);
        util.importTemplateExcel(response, "AR单据分单规则配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "AR单据分单规则配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:spilitConfigAr:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<spilitConfigAr> util = new ExcelUtil<>(spilitConfigAr.class);
        List<spilitConfigAr> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = spilitConfigArService.importspilitConfigAr(dataList, updateSupport, operName);
        return success(message);
    }


    @ApiOperation("查询下拉列表数据")
    @GetMapping("/listDropList")
    public AjaxResult listDropList()
    {
        try {
            return success(spilitConfigArService.listDropList());
        } catch (Exception e) {
            return AjaxResult.error("查询下拉列表失败：" + e.getMessage());
        }
    }

    @ApiOperation("根据集团和系统代码获取客户列表")
    @GetMapping("/getClientList")
    public AjaxResult getClientListByGroupAndSystem(
            @ApiParam(value = "集团代码", required = false)
            @RequestParam(required = false) String groupName,
            @ApiParam(value = "系统代码", required = false)
            @RequestParam(required = false) String systemCode,
            @ApiParam(value = "客户", required = false)
            @RequestParam(required = false) String client)
    {
        try {
            List<MasterData> customerList = spilitConfigArService.getClientListByGroupAndSystem(groupName, systemCode, client);
            return success(customerList);
        } catch (Exception e) {
            return AjaxResult.error("获取客户列表失败：" + e.getMessage());
        }
    }
}
