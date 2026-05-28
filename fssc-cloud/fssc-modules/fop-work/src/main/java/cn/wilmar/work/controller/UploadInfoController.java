package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.Epmpendinginfo;
import com.ruoyi.common.core.domain.R;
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
import cn.wilmar.work.domain.UploadInfo;
import cn.wilmar.work.service.IUploadInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 上传附件模板Controller
 * 
 * @author shijunyi
 * @date 2025-06-26
 */
@Api("上传附件模板")
@RestController
@RequestMapping("/uploadInfo")
public class UploadInfoController extends BaseController
{
    @Autowired
    private IUploadInfoService uploadInfoService;

    @ApiOperation("查询列表")
    @RequiresPermissions("uploadInfo:uploadInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(UploadInfo uploadInfo)
    {
        startPage();
        List<UploadInfo> list = uploadInfoService.selectUploadInfoList(uploadInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("uploadInfo:uploadInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(uploadInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("uploadInfo:uploadInfo:export")
    @Log(title = "上传附件模板", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UploadInfo uploadInfo)
    {
        List<UploadInfo> list = uploadInfoService.selectUploadInfoList(uploadInfo);
        ExcelUtil<UploadInfo> util = new ExcelUtil<UploadInfo>(UploadInfo.class);
        util.exportExcel(response, list, "上传附件模板数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("uploadInfo:uploadInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(uploadInfoService.selectUploadInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("uploadInfo:uploadInfo:add")
    @Log(title = "上传附件模板", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UploadInfo uploadInfo)
    {
        return toAjax(uploadInfoService.saveOrUpdate(uploadInfo));
    }

    @ApiOperation("修改")
    @RequiresPermissions("uploadInfo:uploadInfo:edit")
    @Log(title = "上传附件模板", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UploadInfo uploadInfo)
    {
        try{
            boolean b = uploadInfoService.updateById(uploadInfo);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("uploadInfo:uploadInfo:remove")
    @Log(title = "上传附件模板", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(uploadInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<UploadInfo> util = new ExcelUtil<>(UploadInfo.class);
        util.importTemplateExcel(response, "上传附件模板数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "上传附件模板", businessType = BusinessType.IMPORT)
    @RequiresPermissions("uploadInfo:uploadInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<UploadInfo> util = new ExcelUtil<>(UploadInfo.class);
        List<UploadInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = uploadInfoService.importUploadInfo(dataList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("fileAdd")
    public R<?> fileSave (@RequestBody List<UploadInfo> uploadInfos) {
        uploadInfoService.addFile(uploadInfos);
        return R.ok();
    }

    @ApiOperation("获取foc下载链接")
    @GetMapping("/type/{type}")
    public R getFocFileByDocumentNumber(@PathVariable("type") String type)
    {
        List<UploadInfo> list = uploadInfoService.getFiles(type);
        return R.ok(list);
    }

}
