package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.ApprovalFlow;
import cn.wilmar.work.mapper.ApprovalFlowMapper;
import cn.wilmar.work.service.IApprovalFlowService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.ApprovalScore;
import cn.wilmar.work.service.IApprovalScoreService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审批意见-扣分配置Controller
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@RestController
@RequestMapping("/approvalscore")
public class ApprovalScoreController extends BaseController
{
    @Autowired
    private IApprovalScoreService approvalScoreService;

    @Autowired
    private IApprovalFlowService approvalFlowService;

    @Autowired
    private ApprovalFlowMapper approvalFlowMapper;

    /**
     * 查询审批意见-扣分配置列表
     */
//    @RequiresPermissions("work:ApprovalScore:list")
    @GetMapping("/list")
    public TableDataInfo list(ApprovalScore approvalScore)
    {
        startPage();
        List<ApprovalScore> list = approvalScoreService.selectApprovalScoreList(approvalScore);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:ApprovalScore:list")
    @GetMapping("/listAll")
    public R listAll()
    {
        List<ApprovalScore> list = approvalScoreService.list();
        return R.ok(list);
    }

    /**
     * 导出审批意见-扣分配置列表
     */
    @RequiresPermissions("work:ApprovalScore:export")
    @FopLog(title = "审批意见-扣分配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ApprovalScore approvalScore)
    {
        long count = approvalScoreService.selectApprovalScoreCount(approvalScore);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<ApprovalScore> list = approvalScoreService.selectApprovalScoreList(approvalScore);
        ExcelUtil<ApprovalScore> util = new ExcelUtil<ApprovalScore>(ApprovalScore.class);
        util.exportExcel(response, list, "审批意见-扣分配置数据");
    }

    /**
     * 获取审批意见-扣分配置详细信息
     */
//    @RequiresPermissions("work:ApprovalScore:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(approvalScoreService.selectApprovalScoreById(id));
    }

    /**
     * 新增审批意见-扣分配置
     */
    @RequiresPermissions("work:ApprovalScore:add")
    @FopLog(title = "审批意见-扣分配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ApprovalScore approvalScore)
    {
        return toAjax(approvalScoreService.saveOrUpdate(approvalScore));
    }

    /**
     * 修改审批意见-扣分配置
     */
    @RequiresPermissions("work:ApprovalScore:edit")
    @FopLog(title = "审批意见-扣分配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ApprovalScore approvalScore)
    {
        LambdaQueryWrapper<ApprovalFlow> approvalFlowLambdaQueryWrapper =new LambdaQueryWrapper<>();
        approvalFlowLambdaQueryWrapper.eq(ApprovalFlow::getApprovalOpinionCode,approvalScore.getApprovalOpinionCode()).eq(ApprovalFlow::getIsDeleted,0);
        List<ApprovalFlow> approvalFlowList =approvalFlowMapper.selectList(approvalFlowLambdaQueryWrapper);
        if (approvalFlowList != null && !approvalFlowList.isEmpty()) {
            for (ApprovalFlow approvalFlow : approvalFlowList) {
                approvalFlow.setApprovalOpinion(approvalScore.getApprovalOpinion());
                approvalFlow.setApprovalOpinionType(approvalScore.getApprovalOpinionType());
                approvalFlow.setApprovalOpinionClass(approvalScore.getApprovalOpinionClass());
                approvalFlow.setApprovalOpinionSubclass(approvalScore.getApprovalOpinionSubclass());
                approvalFlowService.updateApprovalFlow(approvalFlow);
            }
        }
        return toAjax(approvalScoreService.saveOrUpdate(approvalScore));
    }

    /**
     * 删除审批意见-扣分配置
     */
    @RequiresPermissions("work:ApprovalScore:remove")
    @FopLog(title = "审批意见-扣分配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(approvalScoreService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ApprovalScore> util = new ExcelUtil<>(ApprovalScore.class);
        util.importTemplateExcel(response, "审批意见-扣分配置数据模板");
    }

    /**
     * 导入审批意见-扣分配置
     */
    @FopLog(title = "审批意见-扣分配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:ApprovalScore:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ApprovalScore> util = new ExcelUtil<>(ApprovalScore.class);
        List<ApprovalScore> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = approvalScoreService.importApprovalScore(dataList, updateSupport, operName);
        return success(message);
    }

    @GetMapping("/backBigType")
    public R getBackBigType(@RequestParam(value = "backBigType") String backBigType,
                             @RequestParam(value = "backSmallType") String backSmallType){
        return R.ok(approvalScoreService.getBackBigType(backBigType, backSmallType));
    }
}
