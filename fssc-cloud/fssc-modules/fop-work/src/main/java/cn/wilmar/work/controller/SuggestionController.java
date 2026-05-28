package cn.wilmar.work.controller;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.domain.SuggestionInfo;
import cn.wilmar.work.domain.dto.SuggestionRemarkDTO;
import cn.wilmar.work.domain.vo.SuggestionVo;
import cn.wilmar.work.mapper.EpmpendingFlowMapper;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.service.IEpmpendingFlowService;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.user.FocUserService;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.Suggestion;
import cn.wilmar.work.service.ISuggestionService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import cn.wilmar.work.mapper.SuggestionMapper;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 我的申请Controller
 *
 * @author shijunyi
 * @date 2025-09-18
 */
@Api("我的申请")
@RestController
@Slf4j
@RequestMapping("/myapply")
public class SuggestionController extends BaseController
{
    @Autowired
    private ISuggestionService suggestionService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private SuggestionMapper suggestionMapper;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private EpmpendingFlowMapper epmpendingFlowMapper;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private FocUserService focUserService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:myapply:list")
    @GetMapping("/list")
    public TableDataInfo list(Suggestion suggestion)
    {
        extracted(suggestion);
        startPage();
        List<Suggestion> list = suggestionService.selectSuggestionList(suggestion);
        return getDataTable(list);
    }

    public void extracted(Suggestion suggestion){
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        if (!"admin".equals(userName)){
            suggestion.setCreateBy(userName);
        }
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("work:myapply:list")
    @GetMapping("/listCan")
    public TableDataInfo listCan(Suggestion suggestion)
    {
        extractedCan(suggestion);
        startPage();
        List<Suggestion> list = suggestionService.selectSuggestionList(suggestion);
        return getDataTable(list);
    }

    public void extractedCan(Suggestion suggestion){
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        if (!"admin".equals(userName)){
            suggestion.setCreateBy(userName);
            suggestion.setBillFlag("1");
            suggestion.setEvaluatorResult("3");
        }
    }

    @ApiOperation("查询瑕疵申请列表")
    @GetMapping("/flawList")
    public TableDataInfo flawList(Suggestion suggestion)
    {
        startPage();
        List<Suggestion> list = suggestionService.selectSuggestionListFlaw(suggestion);
        return getDataTable(list);
    }

    @ApiOperation("查询质量抽检申请列表")
    @GetMapping("/quaList")
    public TableDataInfo quaList(Suggestion suggestion)
    {
        startPage();
        List<Suggestion> list = suggestionService.selectSuggestionListQua(suggestion);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:myapply:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(suggestionService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:myapply:export")
    @Log(title = "我的申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Suggestion suggestion)
    {
        List<Suggestion> list = suggestionService.selectSuggestionList(suggestion);
        ExcelUtil<Suggestion> util = new ExcelUtil<Suggestion>(Suggestion.class);
        util.exportExcel(response, list, "我的申请数据");
    }

    @ApiOperation("导出列表")
    @Log(title = "改善建议报表", businessType = BusinessType.EXPORT)
    @PostMapping("/suggestExport")
    public void suggestExport(HttpServletResponse response, Suggestion suggestion)
    {
        List<SuggestionVo> list = suggestionService.selectSuggestionReportListVo(suggestion);
        ExcelUtil<SuggestionVo> util = new ExcelUtil<SuggestionVo>(SuggestionVo.class);
        util.exportExcel(response, list, "改善建议报表");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:myapply:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(suggestionService.selectSuggestionById(id));
    }

    @ApiOperation("获取修改详细信息")
    @GetMapping("su/{suggestionNumber}")
    public AjaxResult getInfoSu(@PathVariable("suggestionNumber") String suggestionNumber)
    {
        return success(suggestionService.selectSuggestionBySu(suggestionNumber));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:myapply:add")
    @Log(title = "我的申请", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Suggestion suggestion) {
        try {
            // 尝试执行保存逻辑
            Suggestion savedSuggestion = suggestionService.insertSuggestion(suggestion);
            AjaxResult result = AjaxResult.success("新增建议成功");
            result.put("suggestionNumber", savedSuggestion.getSuggestionNumber());
            return result;
        } catch (ServiceException e) {
            // 捕获业务异常（比如保存失败、获取编号失败），返回标准化失败结果
            log.error("新增建议业务失败：", e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            // 捕获其他系统异常（比如空指针、远程调用失败），返回通用提示
            log.error("新增建议系统异常：", e);
            return AjaxResult.error("新增建议失败，请稍后重试");
        }
    }

    @ApiOperation("新增直接发起流程")
    @PostMapping("/submit")
    public AjaxResult addTrue(@RequestBody Suggestion suggestion)
    {
        return toAjax(suggestionService.insertSuggestionTrue(suggestion));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:myapply:edit")
    @Log(title = "我的申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Suggestion suggestion)
    {
        try{
            boolean b = suggestionService.updateSuggestion(suggestion);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("修改直接发起")
    @PostMapping("/editDirect")
    public AjaxResult editDirect(@RequestBody Suggestion suggestion)
    {
        try{
            boolean b = suggestionService.updateSuggestionDic(suggestion);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }



    @Log(title = "我的申请-更新备注", businessType = BusinessType.UPDATE) // 日志标题区分
    @PutMapping("/remark") // 接口路径：在原有基础上加 /remark，语义清晰
    public AjaxResult updateRemark(@RequestBody SuggestionRemarkDTO remarkDTO) {
        try {
            // 1. 校验参数（id 和 remark 不能为空）
            if (remarkDTO.getId() == null || remarkDTO.getRemark() == null) {
                return AjaxResult.error("记录ID和备注内容不能为空");
            }
            Suggestion suggestion = new Suggestion();
            suggestion.setRemark(remarkDTO.getRemark());
            suggestion.setId(remarkDTO.getId());
            // 2. 调用Service层更新备注
            boolean b = suggestionService.updateById(suggestion);
            if (!b) {
                throw new RuntimeException("备注更新失败，原因：记录不存在或并发限制");
            }
            return AjaxResult.success("备注更新成功");
        } catch (Exception e) {
            return AjaxResult.error("备注更新失败：" + e.getMessage());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:myapply:remove")
    @Log(title = "我的申请", businessType = BusinessType.DELETE)
	@DeleteMapping("/{id}")
    public AjaxResult remove(
            @PathVariable String id, // 路径参数：单个申请ID（对应前端 id 参数）
            @RequestBody(required = false) Map<String, String> reasonParam // 请求体：作废原因
    ) {
        String deletedReason = reasonParam != null ? reasonParam.get("deletedReason") : "";
        boolean success = suggestionService.deleteSuggestionById(id, deletedReason);
        return AjaxResult.success(success);
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Suggestion> util = new ExcelUtil<>(Suggestion.class);
        util.importTemplateExcel(response, "我的申请数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "我的申请", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:myapply:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Suggestion> util = new ExcelUtil<>(Suggestion.class);
        List<Suggestion> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = suggestionService.importSuggestion(dataList, updateSupport, operName);
        return success(message);
    }

    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        suggestionService.delFile(id);
        return R.ok();
    }

    @ApiOperation("改善建议审批待办列表")
    @GetMapping("/SuggestList")
    public TableDataInfo SuggestList(Suggestion suggestion){
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        FlowQueryVo flowQueryVo =new FlowQueryVo();
        flowQueryVo.setPageNum(1);
        flowQueryVo.setPageSize(500);
        TableDataInfo<FlowTodoVo> getTodoList =remoteFlowTaskService.getTodoList(String.valueOf(pageDomain.getPageNum()), String.valueOf(500),flowQueryVo, SecurityConstants.INNER);
        log.info("getTodoList: {}", getTodoList);
        List<String> businessIds = new ArrayList<>();
        Map<String,FlowTodoVo> businessIdMap  = new HashMap<>();
        if(getTodoList !=null){
            List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
            if(CollectionUtils.isNotEmpty(flowTodoVoList)){
                for(FlowTodoVo item : flowTodoVoList){
                    if(item.getBusinessId() !=null){
                        businessIds.add(item.getBusinessId());
                        businessIdMap.put(item.getBusinessId(), item);
                    }
                }
            }
        }
        if (businessIds.isEmpty()) {
            return new TableDataInfo();
        }
        suggestion.setBusinessIds(businessIds);
        suggestion.setPageNum((pageNum - 1) * pageSize);
        suggestion.setPageSize(pageSize);
        int total = suggestionMapper.selectSuggestionListCount(suggestion);
        List<Suggestion> list = suggestionMapper.selectSuggestionListDept(suggestion);

        if(CollectionUtils.isNotEmpty(list)){
            for(Suggestion item : list){
                String businessId =item.getSuggestionNumber();
                if(businessId != null && businessIdMap.containsKey(businessId)){
                    FlowTodoVo nodeVo = businessIdMap.get(businessId);
                    item.setTaskId(nodeVo.getTaskId());
                    item.setTaskNodeId(nodeVo.getNodeId());
                    item.setTaskNodeName(nodeVo.getNodeName());
                    item.setCreateByOa(nodeVo.getCreateBy());
                    item.setCreateByTxt(nodeVo.getCreateByTxt());
                    item.setCreateTimeOa(nodeVo.getCreateTime());
                }
            }
        }
        return getDataTableDept(list,total);
    }

    protected <T> TableDataInfo<T> getDataTableDept(List<T> list, int total) {
        TableDataInfo<T> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setMsg("查询成功");
        rspData.setTotal(total);
        return rspData;
    }

    @ApiOperation("改善建议待办列表")
    @GetMapping("/SuggestNonList")
    public TableDataInfo SuggestNonList(Suggestion suggestion){
        startPage();
        String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        List<EpmpendingFlow> listFlow = epmpendingFlowMapper.selectEpmpendingFlowApplyList(usercode);
        log.info("listFlow: {}", listFlow);
        List<String> docuids = new ArrayList<>();
        if(listFlow!= null){
            for(EpmpendingFlow item : listFlow){
                if(item.getDocumentNumber() !=null){
                    docuids.add(item.getDocumentNumber());
                }
            }
        }
        if (docuids.isEmpty()) {
            return new TableDataInfo();
        }
        suggestion.setBusinessIds(docuids);
        int total = suggestionMapper.selectSuggestionListCount(suggestion);
        List<Suggestion> list = suggestionMapper.selectSuggestionListNon(suggestion);
        return getDataTableDept(list,total);
    }

    /**
     * 根据用户账号和目标requestId查询单条待办信息（POST + RequestParam）
     *
     * @param targetRequestId  目标流程RequestId
     * @return TableDataInfo<FlowTodoVo> 待办信息结果
     */
    @PostMapping("/by-request-id")
    public TableDataInfo<FlowTodoVo> getTodoByRequestId(
            @RequestParam(value = "targetRequestId", required = true) String targetRequestId) {
        // 日志记录请求参数
        log.info("开始查询待办信息，adAccount：{}，targetRequestId：{}", targetRequestId);

        // 调用服务层方法
        TableDataInfo<FlowTodoVo> result = suggestionService.todoListByRequestId(targetRequestId);

        log.info("查询待办信息完成，匹配数据条数：{}", result.getTotal());
        return result;
    }

    @ApiOperation("获取单量信息")
    @GetMapping("/getCount")
    public AjaxResult getCount() {
        String userCode = focUserService.getCurrentUsrCode();
        Map<String, Object> result = new HashMap<>();

        // 1. 修改存储过程调用语句，增加第二个参数占位符 ?
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getDocument_NW_count_my(?, ?)}")) {

            // 2. 为第一个参数赋值（用户编码）
            callableStatement.setString(1, userCode);
            // 3. 为第二个参数赋值，固定值 S02
            callableStatement.setString(2, "S02");

            callableStatement.execute();

            try (ResultSet resultSet = callableStatement.getResultSet()) {
                if (resultSet.next()) {
                    int i = resultSet.getInt(1);
                    result.put("urgentClaimableCount", i);
                }
            }
        } catch (SQLException e) {
            return AjaxResult.error("获取单量信息失败，原因：" + e.getMessage());
        }
        return AjaxResult.success(result);
    }

    /**
     * 保存或更新审批流转节点（提取自你原有逻辑）
     */
    @PostMapping("/saveOrUpdate")
    public AjaxResult saveOrUpdateTurnoverNode(@RequestParam("documentNumber") String documentNumber) {
        // 1. 从请求中获取单据信息
        LambdaQueryWrapper<Epmpending> queryWrapper =new LambdaQueryWrapper<>();
        queryWrapper.eq(Epmpending::getDocumentNumber,documentNumber).eq(Epmpending::getIsDeleted,0).eq(Epmpending::getPushTimes,0);
        Epmpending epmpending = epmpendingMapper.selectOne(queryWrapper);

        String userName = SecurityContextHolder.getUserName();
        FopSysUser sysUser = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        String userCode= sysUser.getUserCode();
        String nickName = sysUser.getNickName();

        // 3. 调用你原有的业务方法
        boolean isTurnoverUpdated = epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                epmpending.getId(),
                documentNumber,
                0,
                "FOC一审",
                null,
                "1",
                null,
                null,
                userCode,
                userCode,
                nickName,
                null,
                null,
                new Date(),
                null,
                userCode,
                null,
                "第一节点处理完成",
                true,
                "FOC",
                false
        );

        // 4. 返回结果
        if (isTurnoverUpdated) {
            return AjaxResult.success("审批流转节点保存/更新成功");
        } else {
            return AjaxResult.error("审批流转节点保存/更新失败");
        }
    }

    @ApiOperation("改善建议报表列表 (支持模块筛选)")
    @GetMapping("/suggestReportList")
    public TableDataInfo suggestReportList(Suggestion suggestion) {
        startPage();
        List<Suggestion> list = suggestionService.selectSuggestionReportList(suggestion);
        return getDataTable(list);
    }
}
