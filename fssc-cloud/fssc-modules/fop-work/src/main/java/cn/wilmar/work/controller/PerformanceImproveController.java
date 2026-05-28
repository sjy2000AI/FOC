package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.UploadInfo;
import cn.wilmar.work.mapper.PerformanceImproveMapper;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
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
import cn.wilmar.work.domain.PerformanceImprove;
import cn.wilmar.work.service.IPerformanceImproveService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效改进Controller
 * 
 * @author lujunda
 * @date 2025-10-29
 */
@Api("绩效改进")
@RestController
@RequestMapping("/performanceImprove")
public class PerformanceImproveController extends BaseController
{
    @Autowired
    private IPerformanceImproveService performanceImproveService;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private PerformanceImproveMapper performanceImproveMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceImprove performanceImprove)
    {
        startPage();
        List<PerformanceImprove> list = performanceImproveService.selectPerformanceImproveList(performanceImprove);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceImproveService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "绩效改进", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceImprove performanceImprove)
    {
        List<PerformanceImprove> list = performanceImproveService.selectPerformanceImproveList(performanceImprove);
        ExcelUtil<PerformanceImprove> util = new ExcelUtil<PerformanceImprove>(PerformanceImprove.class);
        util.exportExcel(response, list, "绩效改进数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceImproveService.selectPerformanceImproveById(id));
    }

    @ApiOperation("新增")
    @Log(title = "绩效改进", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceImprove performanceImprove)
    {
        return toAjax(performanceImproveService.saveOrUpdate(performanceImprove));
    }

    @ApiOperation("修改")
    @Log(title = "绩效改进", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceImprove performanceImprove)
    {
        try{
            boolean b = performanceImproveService.updateById(performanceImprove);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "绩效改进", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceImproveService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceImprove> util = new ExcelUtil<>(PerformanceImprove.class);
        util.importTemplateExcel(response, "绩效改进数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效改进", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceImprove> util = new ExcelUtil<>(PerformanceImprove.class);
        List<PerformanceImprove> dataList = util.importExcel(file.getInputStream(),1);
        String operName = FopSecurityUtils.getUsername();
        String message = performanceImproveService.importPerformanceImprove(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("提交绩效改进数据")
    @Log(title = "绩效改进", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody List<PerformanceImprove> dataList) {
        try {
            String message = performanceImproveService.submitPerformanceImprove(dataList);
            return success(message);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("综合岗提交绩效改进")
    @Log(title = "绩效改进", businessType = BusinessType.UPDATE)
    @PostMapping("/genSubmit")
    public AjaxResult genSubmit(@RequestBody PerformanceImprove performanceImprove) {
        try {
            String message = performanceImproveService.genSubmitPerformanceImprove(performanceImprove);
            return success(message);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("查询主任经理待办列表")
    @GetMapping("/deptlist")
    public TableDataInfo deptlist(PerformanceImprove performanceImprove) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        FlowQueryVo flowQueryVo = new FlowQueryVo();
        flowQueryVo.setPageNum(pageNum);
        flowQueryVo.setPageSize(500);
        TableDataInfo<FlowTodoVo> getTodoList = remoteFlowTaskService.getTodoList(
                String.valueOf(pageDomain.getPageNum()),
                String.valueOf(500),
                flowQueryVo,
                SecurityConstants.INNER);
        logger.info("getTodoList: {}", getTodoList);

        List<String> businessIds = new ArrayList<>();
        Map<String, FlowTodoVo> businessIdMap = new HashMap<>();

        if (getTodoList != null) {
            List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
            if (CollectionUtils.isNotEmpty(flowTodoVoList)) {
                for (FlowTodoVo item : flowTodoVoList) {
                    if (item.getBusinessId() != null) {
                        businessIds.add(item.getBusinessId());
                        businessIdMap.put(item.getBusinessId(), item);
                    }
                }
            }
        }

        // 如果无有效业务ID，直接返回空列表
        if (businessIds.isEmpty()) {
            return new TableDataInfo();
        }

        // 设置业务ID到查询条件
        performanceImprove.setBusinessIds(businessIds);
        performanceImprove.setPageNum((pageNum - 1) * pageSize);
        performanceImprove.setPageSize(pageSize);
//        int total = performanceImproveMapper.selectDeptPerformanceImproveCount(performanceImprove);
        List<PerformanceImprove> list = performanceImproveService.selectDeptPerformanceImproveList(performanceImprove);
        int total = list.size();
        if (CollectionUtils.isNotEmpty(list)) {
            for (PerformanceImprove item : list) {
                String businessId = item.getImproveNumber();
                if (businessId != null && businessIdMap.containsKey(businessId)) {
                    FlowTodoVo nodeVo = businessIdMap.get(businessId);
                    item.setTaskId(nodeVo.getTaskId());
                    item.setTaskNodeId(nodeVo.getNodeId());
                    item.setCreateByOa(nodeVo.getCreateBy());
                    item.setCreateByTxt(nodeVo.getCreateByTxt());
                    item.setCreateTimeOa(nodeVo.getCreateTime());
                }
                // 根据 ownerId 查询负责人姓名
                String ownerId = item.getOwnerId();
                if (StringUtils.isNotEmpty(ownerId)) {
                    R<FopSysUser> userResult = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER);
                    logger.info("userResult: {},以及对应的userCode{}", userResult, ownerId);
                    item.setUserName(userResult.getData().getNickName());
                }else {
                    // 当用户信息为空时，可以设置默认值或保持原值
                    item.setUserName("用户usercode不存在"); // 或者设置为 null
                }
            }
        }
        return getDataTableDept(list, total);
    }

    // 分页功能
    protected <T> TableDataInfo<T> getDataTableDept(List<T> list, int total) {
        TableDataInfo<T> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setMsg("查询成功");
        rspData.setTotal(total);
        return rspData;
    }

    /**
     * 刷新达成情况
     */
    @PostMapping("/refreshAchievement")
    public AjaxResult refreshAchievement(@RequestBody List<PerformanceImprove> performanceImproves) {
        try {
            performanceImproveService.refreshAchievements(performanceImproves);
            return success("刷新成功");
        } catch (Exception e) {
            logger.error("刷新达成情况失败", e);
            return error("刷新失败：" + e.getMessage());
        }
    }

    /**
     * 更新OA公共表数据
     * @param performanceImprove 绩效改进数据
     * @return 结果
     */
    @ApiOperation("更新OA公共表")
    @PostMapping("/updateOaPublic")
    public R<Boolean> updateOaPublicTable(@RequestBody PerformanceImprove performanceImprove) {
        try {
            // 调用updateDraft方法更新OA公共表数据
            boolean result = performanceImproveService.updateDraft(performanceImprove, ProcessConstants.Status.IN_PROCESS.getState());
            return R.ok(result, "更新成功");
        } catch (Exception e) {
            logger.error("更新OA公共表失败", e);
            return R.fail("更新失败: " + e.getMessage());
        }
    }

}
