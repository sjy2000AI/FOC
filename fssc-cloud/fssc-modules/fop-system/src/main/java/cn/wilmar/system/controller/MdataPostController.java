package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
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
import cn.wilmar.system.domain.MdataPost;
import cn.wilmar.system.service.IMdataPostService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * SU客服排班Controller
 * 
 * @author lujunda
 * @date 2025-09-28
 */
@Api("SU客服排班")
@RestController
@RequestMapping("/mdataPost")
public class MdataPostController extends BaseController
{
    @Autowired
    private IMdataPostService mdataPostService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:mdataPost:list")
    @GetMapping("/list")
    public TableDataInfo list(MdataPost mdataPost)
    {
        startPage();
        List<MdataPost> list = mdataPostService.selectMdataPostList(mdataPost);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:mdataPost:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(mdataPostService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:mdataPost:export")
    @Log(title = "SU客服排班", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdataPost mdataPost)
    {
        List<MdataPost> list = mdataPostService.selectMdataPostList(mdataPost);
        ExcelUtil<MdataPost> util = new ExcelUtil<MdataPost>(MdataPost.class);
        util.exportExcel(response, list, "SU客服排班数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:mdataPost:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(mdataPostService.selectMdataPostById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:mdataPost:add")
    @Log(title = "SU客服排班", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdataPost mdataPost)
    {
        return toAjax(mdataPostService.saveOrUpdate(mdataPost));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:mdataPost:edit")
    @Log(title = "SU客服排班", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdataPost mdataPost)
    {
        try{
            boolean b = mdataPostService.updateById(mdataPost);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:mdataPost:remove")
    @Log(title = "SU客服排班", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(mdataPostService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<MdataPost> util = new ExcelUtil<>(MdataPost.class);
        util.importTemplateExcel(response, "SU客服排班数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "SU客服排班", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:mdataPost:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<MdataPost> util = new ExcelUtil<>(MdataPost.class);
        List<MdataPost> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = mdataPostService.importMdataPost(dataList, updateSupport, operName);
        return success(message);
    }
}
