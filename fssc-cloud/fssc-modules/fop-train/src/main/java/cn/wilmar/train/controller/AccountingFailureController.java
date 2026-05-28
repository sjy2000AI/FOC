package cn.wilmar.train.controller;

import cn.wilmar.train.domain.AccountingFailure;
import cn.wilmar.train.service.IAccountingFailureService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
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
 * 记账失败Controller
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Api("记账失败")
@RestController
@RequestMapping("/failure")
public class AccountingFailureController extends BaseController
{
    @Autowired
    private IAccountingFailureService accountingFailureService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(AccountingFailure accountingFailure)
    {
        startPage();
        List<AccountingFailure> list = accountingFailureService.selectAccountingFailureList(accountingFailure);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(accountingFailureService.list());
    }


    @ApiOperation("导出列表")
    @FopLog(title = "记账失败", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AccountingFailure accountingFailure)
    {
        List<AccountingFailure> list = accountingFailureService.selectAccountingFailureList(accountingFailure);
        ExcelUtil<AccountingFailure> util = new ExcelUtil<AccountingFailure>(AccountingFailure.class);
        util.exportExcel(response, list, "记账失败数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(accountingFailureService.selectAccountingFailureById(id));
    }

    @ApiOperation("新增")
    @FopLog(title = "记账失败", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AccountingFailure accountingFailure)
    {
        return toAjax(accountingFailureService.saveOrUpdate(accountingFailure));
    }

    @ApiOperation("修改")
    @FopLog(title = "记账失败", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AccountingFailure accountingFailure)
    {
        try{
            boolean b = accountingFailureService.updateById(accountingFailure);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @FopLog(title = "记账失败", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(accountingFailureService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AccountingFailure> util = new ExcelUtil<>(AccountingFailure.class);
        util.importTemplateExcel(response, "记账失败数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "记账失败", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AccountingFailure> util = new ExcelUtil<>(AccountingFailure.class);
        List<AccountingFailure> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = accountingFailureService.importAccountingFailure(dataList, updateSupport, operName);
        return success(message);
    }
}
