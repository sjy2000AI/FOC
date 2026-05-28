package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import cn.wilmar.system.domain.MdataSuSchedule;
import cn.wilmar.system.service.IMdataSuScheduleService;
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
 * @date 2025-09-24
 */
@Api("SU客服排班")
@RestController
@RequestMapping("/schedule")
public class MdataSuScheduleController extends BaseController
{
    @Autowired
    private IMdataSuScheduleService mdataSuScheduleService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:schedule:list")
    @GetMapping("/list")
    public TableDataInfo list(MdataSuSchedule mdataSuSchedule)
    {
        startPage();
        List<MdataSuSchedule> list = mdataSuScheduleService.selectMdataSuScheduleList(mdataSuSchedule);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:schedule:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(mdataSuScheduleService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:schedule:export")
    @Log(title = "SU客服排班", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdataSuSchedule mdataSuSchedule)
    {
        List<MdataSuSchedule> list = mdataSuScheduleService.selectMdataSuScheduleList(mdataSuSchedule);
        ExcelUtil<MdataSuSchedule> util = new ExcelUtil<MdataSuSchedule>(MdataSuSchedule.class);
        util.exportExcel(response, list, "SU客服排班数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:schedule:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(mdataSuScheduleService.selectMdataSuScheduleById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:schedule:add")
    @Log(title = "SU客服排班", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdataSuSchedule mdataSuSchedule)
    {
        // 检查是否存在相同scheduleName和scheduleDate的数据
        QueryWrapper<MdataSuSchedule> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(MdataSuSchedule::getScheduleName, mdataSuSchedule.getScheduleName())
                .eq(MdataSuSchedule::getScheduleDate, mdataSuSchedule.getScheduleDate())
                .eq(MdataSuSchedule::getIsDeleted, "0")
                .last("limit 1");
        MdataSuSchedule existing = mdataSuScheduleService.getOne(queryWrapper);
        logger.info("查询参数：{}", mdataSuSchedule.getScheduleDate());
        logger.info("查询结果：{}", existing);

        if (existing != null) {
            return AjaxResult.error("已存在相同数据，新增失败");
        }

        return toAjax(mdataSuScheduleService.saveOrUpdate(mdataSuSchedule));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:schedule:edit")
    @Log(title = "SU客服排班", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdataSuSchedule mdataSuSchedule)
    {
        try{
            boolean b = mdataSuScheduleService.updateById(mdataSuSchedule);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:schedule:remove")
    @Log(title = "SU客服排班", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(mdataSuScheduleService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<MdataSuSchedule> util = new ExcelUtil<>(MdataSuSchedule.class);
        util.importTemplateExcel(response, "SU客服排班数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "SU客服排班", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:schedule:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<MdataSuSchedule> util = new ExcelUtil<>(MdataSuSchedule.class);
        List<MdataSuSchedule> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = mdataSuScheduleService.importMdataSuSchedule(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 批量排班
     */
    @ApiOperation("批量排班")
    @PostMapping("/batch")
    public AjaxResult batchSchedule(@RequestBody String[] ids)
    {
        logger.info("批量排班");
        logger.info("ids:{}", ids);
        try {
            int result = mdataSuScheduleService.planSuscedule(ids);
            // 根据业务需求调整：>=0表示成功执行，或者>0表示至少处理了一条记录
            boolean success = result >= 0;
            return toAjax(success);
        } catch (Exception e) {
            logger.error("批量排班失败", e);
            return AjaxResult.error("操作失败：" + e.getMessage());
        }
    }
}
