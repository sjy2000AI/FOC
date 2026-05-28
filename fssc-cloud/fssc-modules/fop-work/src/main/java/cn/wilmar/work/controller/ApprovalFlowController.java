package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.ApprovalFlow;
import cn.wilmar.work.service.IApprovalFlowService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审批意见-流程配置Controller
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@RestController
@RequestMapping("/ApprovalFlow")
public class ApprovalFlowController extends BaseController
{
    @Autowired
    private IApprovalFlowService approvalFlowService;

    /**
     * 查询审批意见-流程配置列表aa
     */
//    @RequiresPermissions("work:ApprovalFlow:list")
    @GetMapping("/list")
    public TableDataInfo list(ApprovalFlow approvalFlow)
    {
        startPage();
        List<ApprovalFlow> list = approvalFlowService.selectApprovalFlowList(approvalFlow);
        return getDataTable(list);
    }

    /**
     * 导出审批意见-流程配置列表
     */
    @RequiresPermissions("work:ApprovalFlow:export")
    @FopLog(title = "审批意见-流程配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ApprovalFlow approvalFlow)
    {
        long count = approvalFlowService.selectApprovalFlowCount(approvalFlow);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<ApprovalFlow> list = approvalFlowService.selectApprovalFlowList(approvalFlow);
        ExcelUtil<ApprovalFlow> util = new ExcelUtil<ApprovalFlow>(ApprovalFlow.class);
        util.exportExcel(response, list, "审批意见-流程配置数据");
    }

    /**
     * 获取审批意见-流程配置详细信息
     */
//    @RequiresPermissions("work:ApprovalFlow:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(approvalFlowService.selectApprovalFlowById(id));
    }

    /**
     * 新增审批意见-流程配置
     */
    @RequiresPermissions("work:ApprovalFlow:add")
    @FopLog(title = "审批意见-流程配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ApprovalFlow approvalFlow)
    {
        return toAjax(approvalFlowService.saveOrUpdate(approvalFlow));
    }

    /**
     * 修改审批意见-流程配置
     */
    @RequiresPermissions("work:ApprovalFlow:edit")
    @FopLog(title = "审批意见-流程配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ApprovalFlow approvalFlow)
    {
        return toAjax(approvalFlowService.saveOrUpdate(approvalFlow));
    }

    /**
     * 删除审批意见-流程配置(同步）
     */
	@DeleteMapping("/flow/{approvalOpinionCodes}")
    public void removeApprovalFlow(@PathVariable String[] approvalOpinionCodes)
    {
        try {
            approvalFlowService.removeApprovalFlow(approvalOpinionCodes);
            logger.info("Approval flow  successfully for codes: {}", (Object) approvalOpinionCodes);
        } catch (Exception e) {
            logger.error("Failed to delete approval flow", (Object) approvalOpinionCodes, e);
        }
    }

    /**
     * 删除审批意见-流程配置
     */
    @RequiresPermissions("work:ApprovalFlow:remove")
    @FopLog(title = "审批意见-流程配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(approvalFlowService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ApprovalFlow> util = new ExcelUtil<>(ApprovalFlow.class);
        util.importTemplateExcel(response, "审批意见-流程配置数据模板");
    }

    /**
     * 导入审批意见-流程配置
     */
    @FopLog(title = "审批意见-流程配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:ApprovalFlow:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ApprovalFlow> util = new ExcelUtil<>(ApprovalFlow.class);
        List<ApprovalFlow> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = approvalFlowService.importApprovalFlow(dataList, updateSupport, operName);
        return success(message);
    }


    @ApiOperation("获取下拉列表的初始化信息")
    @GetMapping("/passBackDrop")
    public R getPassBackDrop(@RequestParam(value = "documentNumber") String documentNumber,
                             @RequestParam(value = "pushTimes") Integer pushTimes){
        return R.ok(approvalFlowService.getPassBackDrop(documentNumber, pushTimes));
    }

    @ApiOperation("获取退单意见")
    @GetMapping("/passBack")
    public R getPassBack(@RequestParam(value = "documentNumber") String documentNumber,
                             @RequestParam(value = "pushTimes") Integer pushTimes, @RequestParam(value = "approvalOpinionType") String approvalOpinionType){
        return R.ok(approvalFlowService.getPassBack(documentNumber, pushTimes,approvalOpinionType));
    }
}
