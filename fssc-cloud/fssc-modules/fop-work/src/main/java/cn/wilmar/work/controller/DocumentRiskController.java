package cn.wilmar.work.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.service.IDocumentRiskService;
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
import cn.wilmar.work.domain.DocumentRisk;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 单据风险等级Controller
 * 
 * @author kongjie
 * @date 2023-11-20
 */
@RestController
@RequestMapping("/risk")
public class DocumentRiskController extends BaseController
{
    @Autowired
    private IDocumentRiskService documentRiskService;

    /**
     * 查询单据风险等级列表
     */
//    @RequiresPermissions("work:risk:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumentRisk documentRisk)
    {
        startPage();
        List<DocumentRisk> list = documentRiskService.selectDocumentRiskList(documentRisk);
        return getDataTable(list);
    }

    /**
     * 导出单据风险等级列表
     */
    @RequiresPermissions("work:risk:export")
    @FopLog(title = "单据风险等级", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentRisk documentRisk)
    {
        List<DocumentRisk> list = documentRiskService.selectDocumentRiskList(documentRisk);
        ExcelUtil<DocumentRisk> util = new ExcelUtil<DocumentRisk>(DocumentRisk.class);
        util.exportExcel(response, list, "单据风险等级数据");
    }

    /**
     * 获取单据风险等级详细信息
     */
//    @RequiresPermissions("work:risk:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(documentRiskService.selectDocumentRiskById(id));
    }

    /**
     * 新增单据风险等级
     */
    @RequiresPermissions("work:risk:add")
    @FopLog(title = "单据风险等级", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentRisk documentRisk)
    {
        return toAjax(documentRiskService.insertDocumentRisk(documentRisk));
    }

    /**
     * 修改单据风险等级
     */
    @RequiresPermissions("work:risk:edit")
    @FopLog(title = "单据风险等级", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentRisk documentRisk)
    {
        return toAjax(documentRiskService.updateDocumentRisk(documentRisk));
    }

    /**
     * 删除单据风险等级
     */
    @RequiresPermissions("work:risk:remove")
    @FopLog(title = "单据风险等级", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(documentRiskService.deleteDocumentRiskByIds(ids));
    }
}
