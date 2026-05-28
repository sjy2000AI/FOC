package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.vo.ClearPathValueVO;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointPathvalueService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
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
import cn.wilmar.work.domain.AuditReflect;
import cn.wilmar.work.service.IAuditReflectService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 智能审核字段描述映射Controller
 * 
 * @author kongjie
 * @date 2024-04-08
 */
@Api("智能审核字段描述映射")
@RestController
@RequestMapping("/auditreflect")
public class AuditReflectController extends BaseController
{
    @Autowired
    private IAuditReflectService auditReflectService;

    @Autowired
    private IDocumentAuditResultCheckpointPathvalueService documentAuditResultCheckpointPathvalueService;

    @ApiOperation("查询列表")
//    @RequiresPermissions("work:auditreflect:list")
    @GetMapping("/list")
    public TableDataInfo list(AuditReflect auditReflect)
    {
        startPage();
        List<AuditReflect> list = auditReflectService.selectAuditReflectList(auditReflect);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:auditreflect:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(auditReflectService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:auditreflect:export")
    @FopLog(title = "智能审核字段描述映射", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AuditReflect auditReflect)
    {
        long count = auditReflectService.selectAuditReflectCount(auditReflect);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<AuditReflect> list = auditReflectService.selectAuditReflectList(auditReflect);
        ExcelUtil<AuditReflect> util = new ExcelUtil<AuditReflect>(AuditReflect.class);
        util.exportExcel(response, list, "智能审核字段描述映射数据");
    }

    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:auditreflect:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(auditReflectService.selectAuditReflectById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:auditreflect:add")
    @FopLog(title = "智能审核字段描述映射", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AuditReflect auditReflect)
    {
        return toAjax(auditReflectService.saveOrUpdate(auditReflect));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:auditreflect:edit")
    @FopLog(title = "智能审核字段描述映射", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AuditReflect auditReflect)
    {
        try{
            boolean b = auditReflectService.updateById(auditReflect);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:auditreflect:remove")
    @FopLog(title = "智能审核字段描述映射", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(auditReflectService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AuditReflect> util = new ExcelUtil<>(AuditReflect.class);
        util.importTemplateExcel(response, "智能审核字段描述映射数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "智能审核字段描述映射", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:auditreflect:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AuditReflect> util = new ExcelUtil<>(AuditReflect.class);
        List<AuditReflect> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = auditReflectService.importAuditReflect(dataList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/clear")
    public R clearData(@RequestBody ClearPathValueVO clearPathValueVO){
        try {
            int i = documentAuditResultCheckpointPathvalueService.clearDataByDateRange(clearPathValueVO.getStartDate(), clearPathValueVO.getEndDate());
            return R.ok(null, "清理成功，受影响行数："+i);
        }catch(Exception e){
            return R.fail("清理失败，原因："+e.getMessage());
        }
    }
}
