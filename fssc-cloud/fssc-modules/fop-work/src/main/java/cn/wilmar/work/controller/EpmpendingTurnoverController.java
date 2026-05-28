package cn.wilmar.work.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.EpmpendingTurnover;
import cn.wilmar.work.domain.PositionDesc;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.IPositionDescService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * EPM作业代办审批记录Controller
 * 
 * @author kongjie
 * @date 2024-01-10
 */
@RestController
@RequestMapping("/EpmpendingTurnover")
public class EpmpendingTurnoverController extends BaseController
{
    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IPositionDescService positionDescService;

    /**
     * 查询EPM作业代办审批记录列表
     */
//    @RequiresPermissions("work:EpmpendingTurnover:list")
    @GetMapping("/list")
    public TableDataInfo list(EpmpendingTurnover epmpendingTurnover)
    {
        startPage();
        List<EpmpendingTurnover> list = epmpendingTurnoverService.selectEpmpendingTurnoverList(epmpendingTurnover);
        return getDataTable(list);
    }

    @GetMapping("/listNu")
    public TableDataInfo listNu(EpmpendingTurnover epmpendingTurnover)
    {
        startPage();
        List<EpmpendingTurnover> list = epmpendingTurnoverService.selectEpmpendingTurnoverListNu(epmpendingTurnover);
        return getDataTable(list);
    }

    /**
     * 我的审批记录（数据源已排除单号以 IPA 开头的单据，见 EpmpendingTurnoverServiceImpl#selectEpmpendingTurnoverListMy）
     */
    @GetMapping("/list/my")
    public TableDataInfo listMy(EpmpendingTurnover epmpendingTurnover)
    {
        startPage();
        if (CollectionUtil.isNotEmpty(epmpendingTurnover.getApproveTimeDaterange())) {
            epmpendingTurnover.setApproveTimeStart(epmpendingTurnover.getApproveTimeDaterange().getFirst());
            epmpendingTurnover.setApproveTimeEnd(epmpendingTurnover.getApproveTimeDaterange().getLast());
        }
        List<EpmpendingTurnover> list = epmpendingTurnoverService.selectEpmpendingTurnoverListMy(epmpendingTurnover);
        if (CollUtil.isNotEmpty(list)) {
            for (EpmpendingTurnover turnover : list) {
                turnover.setApprover(getNameByCode(turnover.getApprover()));
                turnover.setOperator(getNameByCode(turnover.getOperator()));
            }
        }
        return getDataTable(list);
    }

    /**
     * 导出我的EPM作业代办审批记录列表（与 /list/my 相同，已排除单号以 IPA 开头的单据）
     */
    @RequiresPermissions("work:EpmpendingTurnover:export")
    @FopLog(title = "我的EPM作业代办审批记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export/my")
    public void exportMy(HttpServletResponse response, EpmpendingTurnover epmpendingTurnover)
    {
        try {
            // 处理日期范围参数
            if (CollectionUtil.isNotEmpty(epmpendingTurnover.getApproveTimeDaterange())) {
                epmpendingTurnover.setApproveTimeStart(epmpendingTurnover.getApproveTimeDaterange().getFirst());
                epmpendingTurnover.setApproveTimeEnd(epmpendingTurnover.getApproveTimeDaterange().getLast());
            }

//            // 1. 获取数据总数并进行数量限制检查
//            long count = epmpendingTurnoverService.selectEpmpendingTurnoverCountForMy(epmpendingTurnover);
//            if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
//                throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
//            }

            // 2. 查询完整数据列表
            List<EpmpendingTurnover> list = epmpendingTurnoverService.selectEpmpendingTurnoverListMy(epmpendingTurnover);
            logger.info("查询到{}条我的审批记录数据，开始处理用户信息", list.size());

            if (CollUtil.isNotEmpty(list)) {
                // 处理用户名称转换
                for (EpmpendingTurnover turnover : list) {
                    turnover.setApprover(getNameByCode(turnover.getApprover()));
                    turnover.setOperator(getNameByCode(turnover.getOperator()));
                }

                // 处理岗位描述信息（如果需要的话）
                Set<String> postCodeSet = new HashSet<>();
                for (EpmpendingTurnover item : list) {
                    if ("1".equals(item.getBussNodeId()) || "2".equals(item.getBussNodeId()) || "3".equals(item.getBussNodeId())){
                        postCodeSet.add(item.getBussNodeName());
                    }
                }

                if (CollUtil.isNotEmpty(postCodeSet)) {
                    List<String> postCodeList = new ArrayList<>(postCodeSet);
                    List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
                    Map<String, String> positionDescMap = positionDescList.stream()
                            .collect(Collectors.toMap(PositionDesc::getPostDesc, PositionDesc::getPostName, (k1, k2) -> k1));

                    for (EpmpendingTurnover turnover : list) {
                        if ("1".equals(turnover.getBussNodeId()) || "2".equals(turnover.getBussNodeId()) || "3".equals(turnover.getBussNodeId())) {
                            String postName = positionDescMap.get(turnover.getBussNodeName());
                            if (StringUtils.isNotEmpty(postName)) {
                                turnover.setBussNodeNameDesc(postName);
                            }
                        }
                    }
                }
            }

            logger.info("我的审批记录数据处理完成，开始导出Excel");

            // 3. 导出Excel
            ExcelUtil<EpmpendingTurnover> util = new ExcelUtil<EpmpendingTurnover>(EpmpendingTurnover.class);
            util.exportExcel(response, list, "我的EPM作业代办审批记录数据");
            logger.info("我的审批记录Excel导出完成");
        } catch (Exception e) {
            logger.error("导出我的EPM作业代办审批记录失败", e);
            throw new ServiceException("导出失败：" + e.getMessage());
        }
    }


    /**
     * 查询EPM作业代办审批记录列表
     */
    @GetMapping("/documentNumber/{documentNumber}/{pushTimes}/{isFromPool}")
    public AjaxResult list(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes, @PathVariable("isFromPool") String isFromPool)
    {
        try{
            List<EpmpendingTurnover> list = epmpendingTurnoverService.selectListByDocumentNumber(documentNumber, pushTimes, isFromPool);
            if (CollUtil.isNotEmpty(list)) {
                // 装配一审、二审、退单的岗位描述
                // 用hashset去重（减少查询量）
                Set<String> postCodeSet = new HashSet<>();
                for (EpmpendingTurnover item : list) {
                    // 只有buss_node_id in (1,2,3)时才为岗位code
                    if ("1".equals(item.getBussNodeId()) || "2".equals(item.getBussNodeId()) || "3".equals(item.getBussNodeId())){
                        postCodeSet.add(item.getBussNodeName());
                    }
                }
                List<String> postCodeList = postCodeSet.stream().toList();
                List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
                Map<String, List<PositionDesc>> positionDescMap =
                        positionDescList.stream().collect(Collectors.groupingBy(PositionDesc::getPostDesc));
                for (EpmpendingTurnover turnover : list) {
                    // 初始化bussNodeNameDesc
                    turnover.setBussNodeNameDesc(turnover.getBussNodeName());
                    // 设置审批人姓名
                    String approverName = turnover.getApprover();
                    String approverDescName = turnover.getApproverDesc();
                    if (approverName == null && approverDescName == null) {
                        turnover.setApprover("");
                    } else if (approverName == null) {
                        turnover.setApprover(approverDescName);
                    } else if (approverDescName == null) {
                        turnover.setApprover(getNameByCode(approverName));
                    } else {
                        turnover.setApprover(approverDescName);
                    }
                    turnover.setAuthorizer(getNameByCode(turnover.getAuthorizer()));
                    turnover.setUserCode(getNameByCode(turnover.getUserCode()));
                    turnover.setCreateBy(getNameByCode(turnover.getCreateBy()));
                    turnover.setOperator(getNameByCode(turnover.getOperator()));
                    // 设置岗位描述 只有buss_node_id in (1,2,3)时才为岗位code
                    if ("1".equals(turnover.getBussNodeId()) || "2".equals(turnover.getBussNodeId()) || "3".equals(turnover.getBussNodeId())) {
                        List<PositionDesc> positionDescList1 = positionDescMap.get(turnover.getBussNodeName());
                        if (CollUtil.isNotEmpty(positionDescList1)) {
                            turnover.setBussNodeNameDesc(positionDescList1.get(0).getPostName());
                        }
                    }
                }
            }
            return AjaxResult.success(list);
        }catch (Exception e){
            return AjaxResult.error("流转记录获取失败，原因："+e);
        }
    }

    /**
     * 导出EPM作业代办审批记录列表
     */
    @RequiresPermissions("work:EpmpendingTurnover:export")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EpmpendingTurnover epmpendingTurnover)
    {
        try {
            // 1. 获取数据总数并进行数量限制检查
            long count = epmpendingTurnoverService.selectEpmpendingTurnoverCount(epmpendingTurnover);
            if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
                throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
            }

            // 2. 查询完整数据列表
            List<EpmpendingTurnover> list = epmpendingTurnoverService.selectEpmpendingTurnoverList(epmpendingTurnover);
            logger.info("查询到{}条数据，开始处理用户信息", list.size());
            logger.info("开始导出数据，参数：{} 其中的筛选后的count为{}", epmpendingTurnover,count);

            if (CollUtil.isNotEmpty(list)) {
                // 3. 处理岗位描述信息（去重后批量查询）
                Set<String> postCodeSet = new HashSet<>();
                for (EpmpendingTurnover item : list) {
                    if ("1".equals(item.getBussNodeId()) || "2".equals(item.getBussNodeId()) || "3".equals(item.getBussNodeId())){
                        postCodeSet.add(item.getBussNodeName());
                    }
                }

                // 批量查询岗位描述
                List<String> postCodeList = new ArrayList<>(postCodeSet);
                List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
                Map<String, String> positionDescMap = positionDescList.stream()
                        .collect(Collectors.toMap(PositionDesc::getPostDesc, PositionDesc::getPostName, (k1, k2) -> k1));

                // 4. 收集所有需要查询的用户code，进行批量处理
                Set<String> userCodeSet = new HashSet<>();
                for (EpmpendingTurnover turnover : list) {
                    if (StringUtils.isNotEmpty(turnover.getApprover())) userCodeSet.add(turnover.getApprover());
                    if (StringUtils.isNotEmpty(turnover.getUserCode())) userCodeSet.add(turnover.getUserCode());
                    if (StringUtils.isNotEmpty(turnover.getCreateBy())) userCodeSet.add(turnover.getCreateBy());
                    if (StringUtils.isNotEmpty(turnover.getAuthorizer())) userCodeSet.add(turnover.getAuthorizer());
                    if (StringUtils.isNotEmpty(turnover.getOperator())) userCodeSet.add(turnover.getOperator());
                }

                // 5. 批量获取用户信息映射
                Map<String, String> userNickNameMap = batchGetUserNickNames(userCodeSet);

                // 6. 使用批量获取的数据更新列表
                for (EpmpendingTurnover turnover : list) {
                    // 更新用户相关信息
                    turnover.setApprover(getNickNameByCode(turnover.getApprover(), userNickNameMap));
                    turnover.setUserCode(getNickNameByCode(turnover.getUserCode(), userNickNameMap));
                    turnover.setCreateBy(getNickNameByCode(turnover.getCreateBy(), userNickNameMap));
                    turnover.setAuthorizer(getNickNameByCode(turnover.getAuthorizer(), userNickNameMap));
                    turnover.setOperator(getNickNameByCode(turnover.getOperator(), userNickNameMap));

                    // 设置岗位描述
                    if ("1".equals(turnover.getBussNodeId()) || "2".equals(turnover.getBussNodeId()) || "3".equals(turnover.getBussNodeId())) {
                        String postName = positionDescMap.get(turnover.getBussNodeName());
                        if (StringUtils.isNotEmpty(postName)) {
                            turnover.setBussNodeNameDesc(postName);
                        }
                    }
                }
            }

            logger.info("数据处理完成，开始导出Excel");

            // 7. 导出Excel
            ExcelUtil<EpmpendingTurnover> util = new ExcelUtil<EpmpendingTurnover>(EpmpendingTurnover.class);
            util.exportExcel(response, list, "EPM作业代办审批记录数据");
            logger.info("Excel导出完成");
        } catch (Exception e) {
            logger.error("导出EPM作业代办审批记录失败", e);
            throw new ServiceException("导出失败：" + e.getMessage());
        }
    }

    /**
     * 批量获取用户昵称映射
     */
    private Map<String, String> batchGetUserNickNames(Set<String> userCodeSet) {
        Map<String, String> nickNameMap = new HashMap<>();
        if (CollUtil.isEmpty(userCodeSet)) {
            return nickNameMap;
        }

        // 分批处理，避免一次性请求过多
        List<String> codeList = new ArrayList<>(userCodeSet);
        int batchSize = 50; // 每批处理50个用户

        for (int i = 0; i < codeList.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, codeList.size());
            List<String> batchCodes = codeList.subList(i, endIndex);

            for (String userCode : batchCodes) {
                try {
                    // 添加超时控制，防止远程调用阻塞
                    FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
                    nickNameMap.put(userCode, sysUser != null ? sysUser.getNickName() : userCode);
                } catch (Exception e) {
                    logger.warn("获取用户信息失败，userCode: {}", userCode, e);
                    nickNameMap.put(userCode, userCode); // 使用原始code避免阻塞
                }
            }
        }
        return nickNameMap;
    }

    /**
     * 根据用户code获取昵称
     */
    private String getNickNameByCode(String userCode, Map<String, String> nickNameMap) {
        if (StringUtils.isEmpty(userCode)) {
            return userCode;
        }
        return nickNameMap.getOrDefault(userCode, userCode);
    }

    /**
     * 获取EPM作业代办审批记录详细信息
     */
//    @RequiresPermissions("work:EpmpendingTurnover:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(epmpendingTurnoverService.selectEpmpendingTurnoverById(id));
    }

    /**
     * 新增EPM作业代办审批记录
     */
    @RequiresPermissions("work:EpmpendingTurnover:add")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EpmpendingTurnover epmpendingTurnover)
    {
        return toAjax(epmpendingTurnoverService.saveOrUpdate(epmpendingTurnover));
    }

    /**
     * 修改EPM作业代办审批记录
     */
    @RequiresPermissions("work:EpmpendingTurnover:edit")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EpmpendingTurnover epmpendingTurnover)
    {
        return toAjax(epmpendingTurnoverService.saveOrUpdate(epmpendingTurnover));
    }

    /**
     * 删除EPM作业代办审批记录
     */
    @RequiresPermissions("work:EpmpendingTurnover:remove")
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingTurnoverService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EpmpendingTurnover> util = new ExcelUtil<>(EpmpendingTurnover.class);
        util.importTemplateExcel(response, "EPM作业代办审批记录数据模板");
    }

    /**
     * 导入EPM作业代办审批记录
     */
    @FopLog(title = "EPM作业代办审批记录", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:EpmpendingTurnover:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EpmpendingTurnover> util = new ExcelUtil<>(EpmpendingTurnover.class);
        List<EpmpendingTurnover> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = epmpendingTurnoverService.importEpmpendingTurnover(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 根据userCode取出username
     * 返回形式：81000000-张三
     * @author kongjie
     */
    public String getNameByCode(String userCode){
        if (StringUtils.isNotEmpty(userCode)) {
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
            if (sysUser!=null){
                return sysUser.getNickName();
            }else{
                return userCode;
            }
        }else {
            return null;
        }
    }

    @ApiOperation("根据单据号获取审批记录列表")
    @GetMapping("/listByNumber")
    public AjaxResult listByNumber(@RequestParam("documentNumber") String documentNumber) {
        try {
            List<EpmpendingTurnover> list = epmpendingTurnoverService.selectTurnoverListByDocumentNumber(documentNumber);
            return AjaxResult.success(list);
        } catch (Exception e) {
            return AjaxResult.error("流转记录获取失败，原因：" + e.getMessage());
        }
    }

}
