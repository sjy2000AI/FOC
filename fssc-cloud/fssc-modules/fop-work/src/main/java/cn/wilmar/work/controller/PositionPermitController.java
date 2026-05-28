package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.domain.PositionPermitBasic;
import cn.wilmar.work.service.IPositionPermitBasicService;
import cn.wilmar.work.service.IPositionPermitService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import java.util.List;

/**
 * 岗位权限Controller
 *
 * @author kongjie
 * @date 2023-11-21
 */
@RestController
@RequestMapping("/permit")
@Api("岗位权限")
public class PositionPermitController extends BaseController
{
    @Autowired
    private IPositionPermitService positionPermitService;

    @Autowired
    private IPositionPermitBasicService positionPermitBasicService;

    /**
     * 查询岗位权限列表
     */
    @ApiOperation("查询岗位权限列表")
//    @RequiresPermissions("work:permit:list")
    @GetMapping("/list")
    public TableDataInfo list(PositionPermit positionPermit)
    {
        startPage();
        List<PositionPermit> list = positionPermitService.selectPositionPermitList(positionPermit);
        return getDataTable(list);
    }

    @GetMapping("getByUserCode")
    public AjaxResult getByUserCode(String id,String keyword) {
        PositionPermit positionPermit = positionPermitService.getByUserCode(id,keyword);
        return success(positionPermit);
    }

    /**
     * 查询基础权限信息列表（按员工）
     */
    @ApiOperation("查询基础权限信息列表")
    @GetMapping("/basic/list")
    public AjaxResult basicList(@RequestParam("userCode") String userCode) {
        return success(positionPermitBasicService.listByUserCode(userCode));
    }

    /**
     * 保存基础权限信息（新增/修改）
     */
    @ApiOperation("保存基础权限信息")
    @PostMapping("/basic")
    public AjaxResult saveBasic(@RequestBody PositionPermitBasic basic) {
        positionPermitBasicService.saveOrUpdateWithAudit(basic);
        return success(basic);
    }

    /**
     * 批量保存基础权限信息
     */
    @ApiOperation("批量保存基础权限信息")
    @PostMapping("/basic/batch")
    public AjaxResult saveBasicBatch(@RequestBody List<PositionPermitBasic> list) {
        positionPermitBasicService.saveOrUpdateBatchWithAudit(list);
        return AjaxResult.success();
    }

    /**
     * 删除基础权限信息
     */
    @ApiOperation("删除基础权限信息")
    @DeleteMapping("/basic/{id}")
    public AjaxResult deleteBasic(@PathVariable("id") String id) {
        positionPermitBasicService.logicDeleteById(id);
        return AjaxResult.success();
    }


    /**
     * 导出岗位权限列表
     */
    @RequiresPermissions("work:permit:export")
    @FopLog(title = "岗位权限", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PositionPermit positionPermit)
    {
        List<PositionPermit> list = positionPermitService.selectPositionPermitListExport(positionPermit);
        ExcelUtil<PositionPermit> util = new ExcelUtil<PositionPermit>(PositionPermit.class);
        util.exportExcel(response, list, "岗位权限配置");
    }

    /**
     * 获取岗位权限详细信息
     */
//    @RequiresPermissions("work:permit:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(positionPermitService.selectPositionPermitById(id));
    }

    /**
     * 新增岗位权限
     */
    @RequiresPermissions("work:permit:add")
    @FopLog(title = "岗位权限", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PositionPermit positionPermit)
    {
        return toAjax(positionPermitService.insertPositionPermit(positionPermit));
    }

    /**
     * 修改岗位权限
     */
    @RequiresPermissions("work:permit:edit")
    @FopLog(title = "岗位权限", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PositionPermit positionPermit)
    {
        return toAjax(positionPermitService.updatePositionPermit(positionPermit));
    }

    /**
     * 删除岗位权限
     */
    @RequiresPermissions("work:permit:remove")
    @FopLog(title = "岗位权限", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(positionPermitService.deletePositionPermitByIds(ids));
    }

    /**
     * 保存**岗信息 （这两个方法所有岗位通用）
     * @author KongJie
     */
    @FopLog(title = "岗位权限-保存岗位信息", businessType = BusinessType.INSERT)
    @PostMapping("/save/zhu")
    public AjaxResult zhu_savePermit(@RequestBody PositionPermit positionPermit){
        positionPermitService.zhu_savePermit(positionPermit);
        return AjaxResult.success();
    }

    /**
     * 修改成熟度
     * @author shijunyi
     */
    @FopLog(title = "岗位权限-保存岗位信息", businessType = BusinessType.INSERT)
    @PostMapping("/save/zhu/xiu")
    public AjaxResult zhu_savePermitXiu(@RequestBody PositionPermit positionPermit){
        positionPermitService.zhu_savePermitXiu(positionPermit);
        return AjaxResult.success();
    }

    /**
     * 删除**岗信息
     * @author KongJie
     */
    @FopLog(title = "岗位权限-保存岗位信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/zhu/{usercode}/{postcode}/{ids}")
    public AjaxResult zhu_delete(@PathVariable String usercode, @PathVariable String postcode,@PathVariable String[] ids)
    {
        int i = positionPermitService.zhu_delete(usercode, postcode, ids);
        return AjaxResult.success();
    }

 @PostMapping("edit")
    public AjaxResult edit(@RequestBody List<PositionPermit> positionPermitList) {
     for (PositionPermit positionPermit : positionPermitList) {
         LambdaUpdateWrapper<PositionPermit> wrapper = new LambdaUpdateWrapper<>();
         wrapper.eq(PositionPermit::getPostId,positionPermit.getPostId());
         wrapper.eq(PositionPermit::getUserCode,positionPermit.getUserCode());
         wrapper.eq(PositionPermit::getIsDeleted,0);
         wrapper.set(PositionPermit::getPostCode,positionPermit.getPostCode());
         positionPermitService.update(wrapper);
     }
     return AjaxResult.success();
 }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PositionPermit> util = new ExcelUtil<>(PositionPermit.class);
        util.importTemplateExcel(response, "岗位权限模板");
    }

    @ApiOperation("导入excel")
    @RequiresPermissions("work:permit:import")
    @FopLog(title = "岗位权限配置", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PositionPermit> util = new ExcelUtil<>(PositionPermit.class);
        List<PositionPermit> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = positionPermitService.importPermit(dataList, updateSupport, operName);
        return success(message);
    }
}
