package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PositionDesc;
import cn.wilmar.work.service.IPositionDescService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 岗位描述Controller
 *
 * @author kongjie
 * @date 2023-11-21
 */
@RestController
@RequestMapping("/desc")
public class PositionDescController extends BaseController
{
    @Autowired
    private IPositionDescService positionDescService;

    /**
     * 查询岗位描述列表
     */
//    @RequiresPermissions("work:desc:list")
    @GetMapping("/list")
    public TableDataInfo list(PositionDesc positionDesc)
    {
        startPage();
        List<PositionDesc> list = positionDescService.selectPositionDescList(positionDesc);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public R<List<PositionDesc>> listAll()
    {
        List<PositionDesc> list = positionDescService.list();
        return R.ok(list);
    }

    @GetMapping("/permitli")
    public R<List<PositionDesc>> permitli(){
        List<PositionDesc> li =positionDescService.getpermitli();
        return R.ok(li);
    }
    /**
     * 导出岗位描述列表
     */
    @RequiresPermissions("work:desc:export")
    @FopLog(title = "岗位描述", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PositionDesc positionDesc)
    {
        List<PositionDesc> list = positionDescService.selectPositionDescList(positionDesc);
        ExcelUtil<PositionDesc> util = new ExcelUtil<PositionDesc>(PositionDesc.class);
        util.exportExcel(response, list, "岗位描述数据");
    }

    /**
     * 获取岗位描述详细信息
     */
//    @RequiresPermissions("work:desc:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(positionDescService.selectPositionDescById(id));
    }

    /**
     * 新增岗位描述
     */
    @Transactional
    @RequiresPermissions("work:desc:add")
    @FopLog(title = "岗位描述", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PositionDesc positionDesc)
    {
        return toAjax(positionDescService.insertPositionDesc(positionDesc));
    }

    /**
     * 修改岗位描述
     */
    @RequiresPermissions("work:desc:edit")
    @FopLog(title = "岗位描述", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PositionDesc positionDesc)
    {
        return toAjax(positionDescService.updatePositionDesc(positionDesc));
    }

    /**
     * 删除岗位描述
     */
    @RequiresPermissions("work:desc:remove")
    @FopLog(title = "岗位描述", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(positionDescService.deletePositionDescByIds(ids));
    }

    /**
     * 供分单规则选择的一审、二审、退单选项
     * @return Map
     * @author kongjie
     */
    @GetMapping("/splitSelect")
    public AjaxResult splitSelect(){
        return AjaxResult.success(positionDescService.splitSelect());
    }


    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PositionDesc> util = new ExcelUtil<>(PositionDesc.class);
        util.importTemplateExcel(response, "岗位描述数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "岗位描述", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:desc:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PositionDesc> util = new ExcelUtil<>(PositionDesc.class);
        List<PositionDesc> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = positionDescService.importPositionDesc(dataList, updateSupport, operName);
        return success(message);
    }
}
