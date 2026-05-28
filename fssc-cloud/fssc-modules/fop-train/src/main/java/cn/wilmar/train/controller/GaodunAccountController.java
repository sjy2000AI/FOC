package cn.wilmar.train.controller;

import cn.wilmar.train.domain.GaodunAccount;
import cn.wilmar.train.service.IGaodunAccountService;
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
 * 高顿映射Controller
 * 
 * @author kongjie
 * @date 2024-02-19
 */
@Api("高顿映射")
@RestController
@RequestMapping("/GaodunAccount")
public class GaodunAccountController extends BaseController
{
    @Autowired
    private IGaodunAccountService gaodunAccountService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:GaodunAccount:list")
    @GetMapping("/list")
    public TableDataInfo list(GaodunAccount gaodunAccount)
    {
        startPage();
        List<GaodunAccount> list = gaodunAccountService.selectGaodunAccountList(gaodunAccount);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:GaodunAccount:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(gaodunAccountService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:GaodunAccount:export")
    @FopLog(title = "高顿映射", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GaodunAccount gaodunAccount)
    {
        List<GaodunAccount> list = gaodunAccountService.selectGaodunAccountList(gaodunAccount);
        ExcelUtil<GaodunAccount> util = new ExcelUtil<GaodunAccount>(GaodunAccount.class);
        util.exportExcel(response, list, "高顿映射数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:GaodunAccount:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(gaodunAccountService.selectGaodunAccountById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:GaodunAccount:add")
    @FopLog(title = "高顿映射", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GaodunAccount gaodunAccount)
    {
        return toAjax(gaodunAccountService.saveOrUpdate(gaodunAccount));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("train:GaodunAccount:edit")
    @FopLog(title = "高顿映射", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<GaodunAccount> gaodunAccountList)
    {
        try{
            boolean b = gaodunAccountService.saveOrUpdateBatch(gaodunAccountList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:GaodunAccount:remove")
    @FopLog(title = "高顿映射", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(gaodunAccountService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<GaodunAccount> util = new ExcelUtil<>(GaodunAccount.class);
        util.importTemplateExcel(response, "高顿映射数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "高顿映射", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:GaodunAccount:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<GaodunAccount> util = new ExcelUtil<>(GaodunAccount.class);
        List<GaodunAccount> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = gaodunAccountService.importGaodunAccount(dataList, updateSupport, operName);
        return success(message);
    }
}
