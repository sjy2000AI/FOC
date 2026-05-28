package cn.wilmar.train.controller;

import cn.wilmar.train.domain.ReturnRate;
import cn.wilmar.train.service.IReturnRateService;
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
 * 退单率Controller
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Api("退单率")
@RestController
@RequestMapping("/rate")
public class ReturnRateController extends BaseController
{
    @Autowired
    private IReturnRateService returnRateService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(ReturnRate returnRate)
    {
        startPage();
        List<ReturnRate> list = returnRateService.selectReturnRateList(returnRate);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(returnRateService.list());
    }


    @ApiOperation("导出列表")
    @FopLog(title = "退单率", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ReturnRate returnRate)
    {
        List<ReturnRate> list = returnRateService.selectReturnRateList(returnRate);
        ExcelUtil<ReturnRate> util = new ExcelUtil<ReturnRate>(ReturnRate.class);
        util.exportExcel(response, list, "退单率数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(returnRateService.selectReturnRateById(id));
    }

    @ApiOperation("新增")
    @FopLog(title = "退单率", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ReturnRate returnRate)
    {
        return toAjax(returnRateService.saveOrUpdate(returnRate));
    }

    @ApiOperation("修改")
    @FopLog(title = "退单率", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ReturnRate returnRate)
    {
        try{
            boolean b = returnRateService.updateById(returnRate);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @FopLog(title = "退单率", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(returnRateService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ReturnRate> util = new ExcelUtil<>(ReturnRate.class);
        util.importTemplateExcel(response, "退单率数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "退单率", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ReturnRate> util = new ExcelUtil<>(ReturnRate.class);
        List<ReturnRate> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = returnRateService.importReturnRate(dataList, updateSupport, operName);
        return success(message);
    }
}
