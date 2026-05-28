package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.exception.CustomException;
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
import cn.wilmar.work.domain.MarketList;
import cn.wilmar.work.service.IMarketListService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 1.0卖场清单Controller
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
@Api("1.0卖场清单")
@RestController
@RequestMapping("/marketList")
public class MarketListController extends BaseController
{
    @Autowired
    private IMarketListService marketListService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:marketList:list")
    @GetMapping("/list")
    public TableDataInfo list(MarketList marketList)
    {
        startPage();
        List<MarketList> list = marketListService.selectMarketListList(marketList);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:marketList:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(marketListService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:marketList:export")
    @Log(title = "1.0卖场清单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketList marketList)
    {
        List<MarketList> list = marketListService.selectMarketListList(marketList);
        ExcelUtil<MarketList> util = new ExcelUtil<MarketList>(MarketList.class);
        util.exportExcel(response, list, "1.0卖场清单数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:marketList:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(marketListService.selectMarketListById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:marketList:add")
    @Log(title = "1.0卖场清单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketList marketList)
    {
        return toAjax(marketListService.saveOrUpdate(marketList));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:marketList:edit")
    @Log(title = "1.0卖场清单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketList marketList)
    {
        try{
            boolean b = marketListService.updateById(marketList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:marketList:remove")
    @Log(title = "1.0卖场清单", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(marketListService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<MarketList> util = new ExcelUtil<>(MarketList.class);
        util.importTemplateExcel(response, "1.0卖场清单数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "1.0卖场清单", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:marketList:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<MarketList> util = new ExcelUtil<>(MarketList.class);
        List<MarketList> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = marketListService.importMarketList(dataList, updateSupport, operName);
        return success(message);
    }
}
