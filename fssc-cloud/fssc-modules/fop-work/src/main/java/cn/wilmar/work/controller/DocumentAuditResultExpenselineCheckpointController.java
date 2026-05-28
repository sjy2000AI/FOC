package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointTurnover;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.domain.dto.CheckpointTurnoverDTO;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointTurnoverService;
import cn.wilmar.work.service.IEpmpendingFlowService;
import cn.wilmar.work.service.IEpmpendingService;
import cn.wilmar.work.service.user.FocUserService;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.log.annotation.FopLog;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.enums.BusinessType;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineCheckpointService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 审核结果2.1-校验点Controller
 *
 * @author kongjie
 * @date 2024-01-14
 */
@Slf4j
@RestController
@RequestMapping("/ResultExpenselineCheckpoint")
public class DocumentAuditResultExpenselineCheckpointController extends BaseController
{
    @Autowired
    private IDocumentAuditResultExpenselineCheckpointService checkpointService;

    @Autowired
    private IEpmpendingFlowService epmpendingFlowService;

    @Autowired
    private IEpmpendingService epmpendingService;

    @Autowired
    private IDocumentAuditResultCheckpointTurnoverService checkpointTurnoverService;

    @Autowired
    private FocUserService focUserService;

    /**
     * 查询数据列表（全量校验点、checkResult不为空）（审核界面使用）
     * @param documentAuditResultExpenselineCheckpoint
     * @return
     */
    @GetMapping("/list")
    public TableDataInfo list(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint) {
        startPage();
        List<DocumentAuditResultExpenselineCheckpoint> list =
                checkpointService.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint, true);
        return getDataTable(list);
    }

    /**
     * 查询数据列表（全量校验点）（校验点记录界面使用）
     * @param documentAuditResultExpenselineCheckpoint
     * @return
     */
    @GetMapping("/checkpoint/list")
    public TableDataInfo listCheckpoint(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint) {
        startPage();
        List<DocumentAuditResultExpenselineCheckpoint> list =
                checkpointService.selectCheckpointListAllTurnover(documentAuditResultExpenselineCheckpoint);
        return getDataTable(list);
    }

    /**
     * 查询审核结果2.1-校验点列表
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:list")
    @GetMapping("/list/{isAll}")
    public TableDataInfo list(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint, @PathVariable("isAll") Boolean isAll) {
        // 根据展开/折叠规则从主表取出校验点
        List<DocumentAuditResultExpenselineCheckpoint> checkpointList =
                checkpointService.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint, isAll);
        return getDataTable(checkpointList);
    }

    /**
     * 获取折叠/展开的数量
     */
    @GetMapping("/foldNum")
    public R getFoldNum(@RequestParam String documentNumber, @RequestParam Integer pushTimes){
        // 获取折叠的数量
        long foldCount = checkpointService.selectCheckpointListFoldCount(documentNumber, pushTimes);
        long unFoldCount = checkpointService.selectCheckpointListUnFoldCount(documentNumber, pushTimes);
        List<Long> countList = new ArrayList<>();
        countList.add(foldCount);
        countList.add(unFoldCount);
        return R.ok(countList);
    }

    /**
     * 查询校验点流转记录
     * @return
     */
    @GetMapping("/allTurnover")
    public TableDataInfo getAllTurnover(DocumentAuditResultExpenselineCheckpoint checkpoint){
        String documentNumber = checkpoint.getDocumentId();
        Integer pushTimes = checkpoint.getPushTimes();

        List<DocumentAuditResultExpenselineCheckpoint> checkpointList = checkpointService.selectCheckpointListAllTurnover(checkpoint);
        List<CheckpointTurnoverDTO> checkpointTurnoverDTOList = new ArrayList<>();
        for (DocumentAuditResultExpenselineCheckpoint item : checkpointList) {
            CheckpointTurnoverDTO checkpointTurnoverDTO = new CheckpointTurnoverDTO();
            // 校验点基本信息拷贝（父子类拷贝）
            BeanUtils.copyProperties(item, checkpointTurnoverDTO);
            // 查询该校验点的checkpoint turnover
            LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper = new LambdaQueryWrapper<>();
            checkpointTurnoverWrapper
                    .eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                    .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                    .eq(DocumentAuditResultCheckpointTurnover::getCheckpointId, item.getId());
            List<DocumentAuditResultCheckpointTurnover> checkpointTurnovers = checkpointTurnoverService.list(checkpointTurnoverWrapper);
            Map<String, List<DocumentAuditResultCheckpointTurnover>> checkpointTurnoverCollect = null;
            if (CollUtil.isNotEmpty(checkpointTurnovers)) {
                checkpointTurnoverCollect = checkpointTurnovers.stream().collect(Collectors.groupingBy(DocumentAuditResultCheckpointTurnover::getCurrentNodeId));
                // 该校验点的一审记录
                List<DocumentAuditResultCheckpointTurnover> checkpointTurnovers1 = checkpointTurnoverCollect.get("1");
                if (CollUtil.isEmpty(checkpointTurnovers1)) {
                    checkpointTurnoverDTO.setIsTurnover1(false);
                } else {
                    checkpointTurnoverDTO.setIsTurnover1(true);
                    checkpointTurnoverDTO.setIsPass1(checkpointTurnovers1.getFirst().getIsPass());
                    checkpointTurnoverDTO.setPassComm1(checkpointTurnovers1.getFirst().getPassComm());
                    checkpointTurnoverDTO.setBackBigType1(checkpointTurnovers1.getFirst().getBackBigType());
                    checkpointTurnoverDTO.setBackSmallType1(checkpointTurnovers1.getFirst().getBackSmallType());
                    checkpointTurnoverDTO.setBackComm1(checkpointTurnovers1.getFirst().getBackComm());
                    checkpointTurnoverDTO.setBusStanComm1(checkpointTurnovers1.getFirst().getBusStanComm());
                }

                // 该校验点的二审记录
                List<DocumentAuditResultCheckpointTurnover> checkpointTurnovers2 = checkpointTurnoverCollect.get("2");
                if (CollUtil.isEmpty(checkpointTurnovers2)) {
                    checkpointTurnoverDTO.setIsTurnover2(false);
                } else {
                    checkpointTurnoverDTO.setIsTurnover2(true);
                    checkpointTurnoverDTO.setIsPass2(checkpointTurnovers2.getFirst().getIsPass());
                    checkpointTurnoverDTO.setPassComm2(checkpointTurnovers2.getFirst().getPassComm());
                    checkpointTurnoverDTO.setBackBigType2(checkpointTurnovers2.getFirst().getBackBigType());
                    checkpointTurnoverDTO.setBackSmallType2(checkpointTurnovers2.getFirst().getBackSmallType());
                    checkpointTurnoverDTO.setBackComm2(checkpointTurnovers2.getFirst().getBackComm());
                    checkpointTurnoverDTO.setBusStanComm2(checkpointTurnovers2.getFirst().getBusStanComm());
                }
                // 该校验点的退单记录
                List<DocumentAuditResultCheckpointTurnover> checkpointTurnovers3 = checkpointTurnoverCollect.get("3");
                if (CollUtil.isEmpty(checkpointTurnovers3)) {
                    checkpointTurnoverDTO.setIsTurnover3(false);
                } else {
                    checkpointTurnoverDTO.setIsTurnover3(true);
                    checkpointTurnoverDTO.setIsPass3(checkpointTurnovers3.getFirst().getIsPass());
                    checkpointTurnoverDTO.setPassComm3(checkpointTurnovers3.getFirst().getPassComm());
                    checkpointTurnoverDTO.setBackBigType3(checkpointTurnovers3.getFirst().getBackBigType());
                    checkpointTurnoverDTO.setBackSmallType3(checkpointTurnovers3.getFirst().getBackSmallType());
                    checkpointTurnoverDTO.setBackComm3(checkpointTurnovers3.getFirst().getBackComm());
                    checkpointTurnoverDTO.setBusStanComm3(checkpointTurnovers3.getFirst().getBusStanComm());
                }
            }else{
                checkpointTurnoverDTO.setIsTurnover1(false);
                checkpointTurnoverDTO.setIsTurnover2(false);
                checkpointTurnoverDTO.setIsTurnover3(false);
            }
            checkpointTurnoverDTOList.add(checkpointTurnoverDTO);
        }
        return getDataTable(checkpointTurnoverDTOList);
    }


    @PostMapping("/comm/v1")
    public R getCheckpointCommV1(@RequestBody JSONObject paramBody){
        String documentNumber = paramBody.getString("documentNumber");
        Integer pushTimes = paramBody.getInteger("pushTimes");
        // 查询epmpendingFlow
        LambdaQueryWrapper<EpmpendingFlow> epmpendingFlowWrapper = new LambdaQueryWrapper<>();
        epmpendingFlowWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getPushTimes, pushTimes)
                .orderByDesc(BaseEntity::getCreateTime)
                .last("limit 1");
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getOne(epmpendingFlowWrapper);
        String comm = "";
        // 只有epmpendingFlow存在的时候，才允许进行下面的逻辑
        if(epmpendingFlow != null) {
            String currentNodeId = epmpendingFlow.getCurrentNodeId();
            // 只有在退单才设置
            if ("3".equals(currentNodeId)) {
                // 一审
                LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper1 = new LambdaQueryWrapper<>();
                checkpointTurnoverWrapper1.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                        .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                        .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, 1)
                        .orderByDesc(BaseEntity::getCreateTime)
                        .last("limit 1");
                DocumentAuditResultCheckpointTurnover checkpointTurnover1 = checkpointTurnoverService.getOne(checkpointTurnoverWrapper1);
                String comm1 = "";
                if (checkpointTurnover1 != null) {
                    String passComm1 = checkpointTurnover1.getPassComm();
                    String backComm1 = checkpointTurnover1.getBackComm();
                    comm1 = (Long.valueOf(1)).equals(checkpointTurnover1.getIsPass()) ?
                            (StringUtils.isEmpty(passComm1) ? "" : String.format("%s；", passComm1)) :
                            (StringUtils.isEmpty(backComm1) ? "" : String.format("%s；", backComm1));
                }
                // 二审
                LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper2 = new LambdaQueryWrapper<>();
                checkpointTurnoverWrapper2.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                        .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                        .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, 2)
                        .orderByDesc(BaseEntity::getCreateTime)
                        .last("limit 1");
                DocumentAuditResultCheckpointTurnover checkpointTurnover2 = checkpointTurnoverService.getOne(checkpointTurnoverWrapper2);
                String comm2 = "";
                if (checkpointTurnover2 != null) {
                    String passComm2 = checkpointTurnover2.getPassComm();
                    String backComm2 = checkpointTurnover2.getBackComm();
                    comm2 = (Long.valueOf(1)).equals(checkpointTurnover2.getIsPass()) ?
                            (StringUtils.isEmpty(passComm2) ? "" : String.format("%s", passComm2)) :
                            (StringUtils.isEmpty(backComm2) ? "" : String.format("%s", backComm2));
                }
                comm = (StringUtils.isEmpty(comm1) ? "" : comm1)
                        + (StringUtils.isEmpty(comm2) ? "" : comm2);
                comm = comm.trim();
                if(comm.endsWith("；")){
                    comm = comm.substring(0,comm.length()-1);
                }
            }
        }
        return R.ok(comm);
    }

    /**
     * 导出审核结果2.1-校验点列表
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:export")
    @FopLog(title = "审核结果校验点", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint)
    {
        long count = checkpointService.selectCheckpointListAllTurnoverCount(documentAuditResultExpenselineCheckpoint);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<DocumentAuditResultExpenselineCheckpoint> list = checkpointService.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint, true);
        ExcelUtil<DocumentAuditResultExpenselineCheckpoint> util = new ExcelUtil<DocumentAuditResultExpenselineCheckpoint>(DocumentAuditResultExpenselineCheckpoint.class);
        util.exportExcel(response, list, "审核结果2.1-校验点数据");
    }

    /**
     * 获取审核结果2.1-校验点详细信息
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(checkpointService.selectDocumentAuditResultExpenselineCheckpointById(id));
    }

    /**
     * 新增审核结果2.1-校验点
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:add")
    @FopLog(title = "审核结果校验点", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint)
    {
        //'是否通过'默认和校验结果一致
        documentAuditResultExpenselineCheckpoint.setIsPass(documentAuditResultExpenselineCheckpoint.getCheckResult());
        return toAjax(checkpointService.saveOrUpdate(documentAuditResultExpenselineCheckpoint));
    }

    /**
     * 修改审核结果2.1-校验点
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:edit")
    @FopLog(title = "审核结果校验点", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint)
    {
        return toAjax(checkpointService.saveOrUpdate(documentAuditResultExpenselineCheckpoint));
    }

    @ApiOperation("校验点暂存")
    @FopLog(title = "审核结果校验点", businessType = BusinessType.UPDATE)
    @PutMapping("/batch")
    public AjaxResult editBatch(@RequestBody List<DocumentAuditResultExpenselineCheckpoint> documentAuditResultExpenselineCheckpointList)
    {
        if (!documentAuditResultExpenselineCheckpointList.isEmpty()){
            String documentNumber = documentAuditResultExpenselineCheckpointList.get(0).getDocumentId();
            Integer pushTimes = documentAuditResultExpenselineCheckpointList.get(0).getPushTimes();
            // 获取当前节点信息
            LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(EpmpendingFlow::getPushTimes, pushTimes)
                    .orderByDesc(EpmpendingFlow::getCreateTime)
                    .last("limit 1");
            EpmpendingFlow epmpendingFlow = epmpendingFlowService.getOne(wrapper);
            String currentNode = epmpendingFlow.getCurrentNode();
            String currentNodeId = epmpendingFlow.getCurrentNodeId();
            String ownerId = epmpendingFlow.getOwnerId();
            // 清空checkpoint turnover表
            LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper = new LambdaQueryWrapper<>();
            checkpointTurnoverWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                    .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                    .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, currentNodeId);
            checkpointTurnoverService.remove(checkpointTurnoverWrapper);
            // 插入checkpoint turnover表
            List<DocumentAuditResultCheckpointTurnover> checkpointTurnoverList = new ArrayList<>();
            for(DocumentAuditResultExpenselineCheckpoint item : documentAuditResultExpenselineCheckpointList){
                DocumentAuditResultCheckpointTurnover checkpointTurnover = new DocumentAuditResultCheckpointTurnover();
                checkpointTurnover.setDocumentNumber(documentNumber);
                checkpointTurnover.setPushTimes(pushTimes);
                checkpointTurnover.setCheckpointId(item.getId());
                checkpointTurnover.setCurrentNode(currentNode);
                checkpointTurnover.setCurrentNodeId(currentNodeId);
                checkpointTurnover.setOwnerId(ownerId);
                checkpointTurnover.setIsPass(item.getIsPass());
                checkpointTurnover.setPassComm(item.getPassComm());
                checkpointTurnover.setBackBigType(item.getBackBigType());
                checkpointTurnover.setBackSmallType(item.getBackSmallType());
                checkpointTurnover.setBackComm(item.getBackComm());
                checkpointTurnover.setBusStanComm(item.getBusStanComm());
                checkpointTurnover.setTaskStartTime(item.getCreateTime());
                checkpointTurnover.setTaskEndTime(new Date());
                checkpointTurnoverList.add(checkpointTurnover);
            }
            // 批量保存checkpointTurnoverList
            checkpointTurnoverService.saveBatch(checkpointTurnoverList);
        }

        return toAjax(checkpointService.updateBatchById(documentAuditResultExpenselineCheckpointList));
    }

    @FopLog(title = "审核结果校验点（暂存）", businessType = BusinessType.UPDATE)
    @PutMapping("/batch/temp")
    public AjaxResult editBatchTemp(@RequestBody List<DocumentAuditResultExpenselineCheckpoint> documentAuditResultExpenselineCheckpointList)
    {
        if (CollUtil.isNotEmpty(documentAuditResultExpenselineCheckpointList)) {
            DocumentAuditResultExpenselineCheckpoint checkpointListFirst = documentAuditResultExpenselineCheckpointList.getFirst();
            String documentNumber = checkpointListFirst.getDocumentId();
            Integer pushTimes = checkpointListFirst.getPushTimes();

            // 判断当前用户是否是认领人
            EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
            Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
            boolean isCurrentUser = false;
            String currentUsrCode = focUserService.getCurrentUsrCode();
            if (StringUtils.isNotEmpty(currentUsrCode) && currentUsrCode.equals(epmpendingFlow.getOwnerId())){
                isCurrentUser = true;
            }else if (StringUtils.isEmpty(currentUsrCode)){         // feign远程提交的场景，不校验
                isCurrentUser = true;
            }
            if (!isCurrentUser){
                return AjaxResult.error("单据已被转办，不可暂存");
            }

            // 只有节点=4||8才允许修改
            if (!("4".equals(epmpending.getBillFlag()) || "8".equals(epmpending.getBillFlag()))){
                return AjaxResult.error("当前单据状态不允许修改");
            }

            // 将校验点更新到数据库中
            checkpointService.updateBatchById(documentAuditResultExpenselineCheckpointList);
            // 2024-7-31：这里不使用全量校验点
            // 查出全量校验点（更新后的记录）
//            LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointLambdaQueryWrapper = new LambdaQueryWrapper<>();
//            checkpointLambdaQueryWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
//                    .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
//            List<DocumentAuditResultExpenselineCheckpoint> list = documentAuditResultExpenselineCheckpointService.list(checkpointLambdaQueryWrapper);

            // 将校验点记录存到checkpoint turnover表中
            checkpointTurnoverService.saveCheckpointTurnover(documentAuditResultExpenselineCheckpointList, documentNumber, pushTimes);
        }
        return AjaxResult.success("暂存成功");
    }

    /**
     * 删除审核结果2.1-校验点
     */
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:remove")
    @FopLog(title = "审核结果2.1-校验点", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(checkpointService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumentAuditResultExpenselineCheckpoint> util = new ExcelUtil<>(DocumentAuditResultExpenselineCheckpoint.class);
        util.importTemplateExcel(response, "审核结果2.1-校验点数据模板");
    }

    /**
     * 导入审核结果2.1-校验点
     */
    @FopLog(title = "审核结果2.1-校验点", businessType = BusinessType.IMPORT)
//    @RequiresPermissions("work:ResultExpenselineCheckpoint:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumentAuditResultExpenselineCheckpoint> util = new ExcelUtil<>(DocumentAuditResultExpenselineCheckpoint.class);
        List<DocumentAuditResultExpenselineCheckpoint> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = checkpointService.importDocumentAuditResultExpenselineCheckpoint(dataList, updateSupport, operName);
        return success(message);
    }

}
