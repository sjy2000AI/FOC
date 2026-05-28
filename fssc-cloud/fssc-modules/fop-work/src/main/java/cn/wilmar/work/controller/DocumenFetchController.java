package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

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
import cn.wilmar.work.domain.DocumenFetch;
import cn.wilmar.work.service.IDocumenFetchService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 抓单量配置Controller
 * 
 * @author kongjie
 * @date 2024-01-14
 */
@RestController
@RequestMapping("/DocumenFetch")
public class DocumenFetchController extends BaseController
{
    @Autowired
    private IDocumenFetchService documenFetchService;

    /**
     * 查询抓单量配置列表
     */
//    @RequiresPermissions("work:DocumenFetch:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumenFetch documenFetch)
    {
        startPage();
        List<DocumenFetch> list = documenFetchService.selectDocumenFetchList(documenFetch);
        return getDataTable(list);
    }

    /**
     * 导出抓单量配置列表
     */
    @RequiresPermissions("work:DocumenFetch:export")
    @FopLog(title = "抓单量配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumenFetch documenFetch)
    {
        List<DocumenFetch> list = documenFetchService.selectDocumenFetchList(documenFetch);
        ExcelUtil<DocumenFetch> util = new ExcelUtil<DocumenFetch>(DocumenFetch.class);
        util.exportExcel(response, list, "抓单量配置数据");
    }

    /**
     * 获取抓单量配置详细信息
     */
//    @RequiresPermissions("work:DocumenFetch:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documenFetchService.selectDocumenFetchById(id));
    }

    /**
     * 新增抓单量配置
     */
    @RequiresPermissions("work:DocumenFetch:add")
    @FopLog(title = "抓单量配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumenFetch documenFetch)
    {
        return toAjax(documenFetchService.saveOrUpdate(documenFetch));
    }

    /**
     * 修改抓单量配置
     */
    @RequiresPermissions("work:DocumenFetch:edit")
    @FopLog(title = "抓单量配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumenFetch documenFetch)
    {
        return toAjax(documenFetchService.saveOrUpdate(documenFetch));
    }

    /**
     * 删除抓单量配置
     */
    @RequiresPermissions("work:DocumenFetch:remove")
    @FopLog(title = "抓单量配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documenFetchService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumenFetch> util = new ExcelUtil<>(DocumenFetch.class);
        util.importTemplateExcel(response, "抓单量配置数据模板");
    }

    /**
     * 导入抓单量配置
     */
    @FopLog(title = "抓单量配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:DocumenFetch:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumenFetch> util = new ExcelUtil<>(DocumenFetch.class);
        List<DocumenFetch> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = documenFetchService.importDocumenFetch(dataList, updateSupport, operName);
        return success(message);
    }
}
