package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcBatchForm;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSapDataDele;
import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.domain.dto.RuleResultMsg;
import cn.wilmar.acrc.domain.vo.BatchMatchParamVO;
import cn.wilmar.acrc.domain.vo.MergeAcctDataVO;
import cn.wilmar.acrc.enums.AcrcExCodeEnum;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcBatchBizLogicService;
import cn.wilmar.acrc.service.IAcrcBatchFormService;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormDiscountFeeService;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import cn.wilmar.acrc.service.IAcrcFormSapDataDeleService;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcSapWsService;
import cn.wilmar.acrc.service.IAcrcWebLockService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormSpreadRppiService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcBatchFormController
 * @Description: 对账平台对账批次数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-01-04 9:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-04 9:31
 * @Comments: 对账平台对账批次数据处理
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrcBatchForm")
@Api(tags = "对账平台对账批次信息")
@Slf4j
public class AcrcBatchFormController extends BaseController {

    private final IAcrcFormItemProcessService acrcFormItemProcessService;
    private final IAcrcBatchFormService acrcBatchFormService;
    private final IAcrcBatchBizLogicService acrcBatchBizLogicService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;
    private final IAcrcSapWsService sapWsService;
    private final IDiffFormSpreadRppiService diffFormSpreadRppiService;
    private final IAcrcFormSapDataService sapDataService;
    private final IAcrcFormDiscountFeeService acrcFormDiscountFeeService;
    private final IAcrcWebLockService webLockService;
    private final IAcrcFormSapDataDeleService sapDataDeleService;

    @Autowired
    public AcrcBatchFormController(
            IAcrcFormItemProcessService acrcFormItemProcessService,
            IAcrcBatchFormService acrcBatchFormService,
            IAcrcBatchBizLogicService acrcBatchBizLogicService,
            ICommCcpHeadService commCcpHeadService,
            IAcrcFormBatchHeadService acrcFormBatchHeadService,
            IAcrcSapWsService sapWsService,
            IDiffFormSpreadRppiService diffFormSpreadRppiService,
            IAcrcFormSapDataService sapDataService,
            IAcrcFormDiscountFeeService acrcFormDiscountFeeService, IAcrcWebLockService webLockService, IAcrcFormSapDataDeleService sapDataDeleService){
        this.acrcFormItemProcessService = acrcFormItemProcessService;
        this.acrcBatchFormService = acrcBatchFormService;
        this.acrcBatchBizLogicService = acrcBatchBizLogicService;
        this.commCcpHeadService = commCcpHeadService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.sapWsService = sapWsService;
        this.diffFormSpreadRppiService = diffFormSpreadRppiService;
        this.sapDataService = sapDataService;
        this.acrcFormDiscountFeeService = acrcFormDiscountFeeService;
        this.webLockService = webLockService;
        this.sapDataDeleService = sapDataDeleService;
    }

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 更新或保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:45
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "保存对账批次数据", notes = "保存对账批次数据", httpMethod = "POST")
    @PostMapping("/batchForm")
    public R saveBatchForm(@RequestBody AcrcBatchForm acrcBatchForm) {
        try {
            if (ObjectUtil.isNotEmpty(acrcBatchForm)) {
                boolean rs = acrcBatchFormService.saveBatchForm(acrcBatchForm);
                if (rs) {
                    return R.ok(null, "保存对账批次信息成功！");
                } else {
                    return R.fail("保存对账批次信息失败！");
                }
            } else {
                return R.fail("保存对账批次信息为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("保存对账批次信息报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 更新或保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:45
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "更新对账批次数据", notes = "更新对账批次数据", httpMethod = "PUT")
    @PutMapping("/batchForm")
    public R saveOrUpdateBatchForm(@RequestBody AcrcBatchForm acrcBatchForm) {
        try {
            if (ObjectUtil.isNotEmpty(acrcBatchForm)) {
                boolean rs = acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
                if (rs) {
                    return R.ok(null, "更新对账批次信息成功！");
                } else {
                    return R.fail("更新对账批次信息失败！");
                }
            } else {
                return R.fail("更新对账批次信息为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("更新对账批次信息报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    /**
     * @MethodName: deleteBatchForm
     * @Description: 删除对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:47
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "删除对账批次数据", notes = "删除对账批次数据", httpMethod = "DELETE")
    @DeleteMapping("/batchForm")
    public R deleteBatchForm(@RequestBody AcrcBatchForm acrcBatchForm) {
        try {
            if (ObjectUtil.isNotEmpty(acrcBatchForm)) {
                boolean rs = acrcBatchFormService.deleteBatchForm(acrcBatchForm);
                if (rs) {
                    return R.ok(null, "对账批次删除成功！");
                } else {
                    return R.fail("对账批次删除失败！");
                }
            } else {
                return R.fail("对账批次信息为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("删除对账批次报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    /**
     * @MethodName: deleteFormByBatchNo
     * @Description: 根据对账批次号删除整个批次
     * @Author: yangmingrui
     * @Date: 2024/1/9 16:40
     * @param: batchNo
     * @return: com.ruoyi.common.core.domain.R
     */
    @Log(title = "删除对账批次数据", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除对账批次数据", notes = "删除对账批次数据", httpMethod = "DELETE")
    @DeleteMapping("/batchFormAll/{batchNo}")
    public R deleteFormByBatchNo(@ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo) {
        try {
            if (StringUtils.isEmpty(batchNo)) {
                return R.fail(AcrcExCodeEnum.E_BATCH_NO_NULL.getMsg());
            }

            //删除对账批次校验
            String checkMsg = acrcBatchFormService.checkForOps(batchNo);
            if (StringUtils.isNotEmpty(checkMsg)) {
                return R.fail(checkMsg);
            }

            AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            int isSubmit = NumberUtil.nullToZero(head.getIsSubmit());
            if(1 == isSubmit){
                //如果只是提交，则需要调用接口删除已对账标记
                boolean rs = sapWsService.deleteSapAcctMark(batchNo);
                if(rs){
                    //撤销提交金税开票操作成功，再删除对账批次
                    rs = acrcBatchFormService.deleteBatchMarkDeleMkt(batchNo);
                    if (rs) {
                        return R.ok(null, "对账批次删除成功，客户数据已被标记删除！");
                    } else {
                        return R.fail("对账批次删除失败！");
                    }
                }else{
                    return R.fail("撤销提交金税开票操作失败！");
                }
            }else{
                boolean rs = acrcBatchFormService.deleteBatchMarkDeleMkt(batchNo);
                if (rs) {
                    return R.ok(null, "对账批次删除成功，客户数据已被标记删除！");
                } else {
                    return R.fail("对账批次删除失败！");
                }
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("删除对账批次{0}报错，异常信息：{1}", batchNo, e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    /**
     * @MethodName: queryBatchForm
     * @Description: 查询对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:53
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.AcrcBatchForm>
     */
    @ApiOperation(value = "查询对账批次信息", notes = "根据对账批次号，数据来源查询对账批次信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "batchNo", value = "对账批次号", dataType = "String", required = true),
            @ApiImplicitParam(name = "sourceType", value = "数据来源：U-未匹配；MD-已匹配", dataType = "String")
    })
    @GetMapping(value = {"/batchForm/{batchNo}/{sourceType}", "/batchForm/{batchNo}"})
    public R<AcrcBatchForm> queryBatchForm(
            @ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo,
            @ApiParam(value = "数据来源：U-未匹配；MD-已匹配") @PathVariable(value = "sourceType", required = false) String sourceType) {
        try {
            if (StringUtils.isNotEmpty(batchNo)) {
                return R.ok(acrcBatchFormService.queryBatchForm(batchNo, sourceType), "Success");
            } else {
                return R.fail("查询对账批次数据失败,对账批次号为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("删除对账批次报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }


    /**
     * @MethodName: getItemProcess
     * @Description: 查询行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2024/1/10 15:10
     * @param: batchNo
     * @param: businessId
     * @param: procType
     * @param: itemId
     * @param: dataCatg
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.AcrcFormItemProcess>>
     */
    @ApiOperation(value = "查询行项目子流程信息", notes = "根据filter查询行项目触发的子流程信息", httpMethod = "GET")
    @GetMapping("/itemProcess")
    public R<List<AcrcFormItemProcess>> getItemProcess(
            @ApiParam(value = "对账批次号") @RequestParam(value = "batchNo", required = false) String batchNo,
            @ApiParam(value = "业务单号") @RequestParam(value = "businessId", required = false) String businessId,
            @ApiParam(value = "流程类型") @RequestParam(value = "procType", required = false) String procType,
            @ApiParam(value = "行项目表ID") @RequestParam(value = "itemId", required = false) Long itemId,
            @ApiParam(value = "数据类别：S-我司数据；M-客户数据") @RequestParam(value = "dataCatg", required = false) String dataCatg) {
        if (StringUtils.isNotEmpty(batchNo) || StringUtils.isNotEmpty(businessId) || StringUtils.isNotEmpty(procType)
                || ObjectUtil.isNotEmpty(itemId) || StringUtils.isNotEmpty(dataCatg)) {
            AcrcFormItemProcess acrcFormItemProcess = new AcrcFormItemProcess();
            //对账批次号
            acrcFormItemProcess.setBatchNo(batchNo);
            //业务单号
            acrcFormItemProcess.setBusinessId(businessId);
            //流程类型
            acrcFormItemProcess.setProcType(procType);
            //行项目id
            acrcFormItemProcess.setItemId(itemId);
            //数据标识：S-我司数据；M-客户数据；
            acrcFormItemProcess.setDataCatg(dataCatg);
            return R.ok(acrcFormItemProcessService.getItemProcess(acrcFormItemProcess), "Success");
        } else {
            return R.fail("查询行项目子流程信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: saveOrUpdateItemProc
     * @Description: 保存或更新行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:00
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "保存或更新行项目子流程信息", notes = "系统自动判断保存或更新行项目触发的子流程信息", httpMethod = "PUT")
    @PutMapping("/itemProcess")
    public R saveOrUpdateItemProc(@RequestBody List<AcrcFormItemProcess> list) {
        int rows = acrcFormItemProcessService.coverItemProcData(list);
        if (rows>0) {
            return R.ok(null, "更新行项目子流程信息成功！");
        } else {
            return R.fail("更新行项目子流程信息失败！");
        }
    }

    /**
     * @MethodName: saveOrUpdateItemProc
     * @Description: 保存行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:00
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "保存行项目子流程信息", notes = "保存行项目触发的子流程信息", httpMethod = "POST")
    @PostMapping("/itemProcess")
    public R saveItemProc(@RequestBody List<AcrcFormItemProcess> list) {
        boolean rs = acrcFormItemProcessService.saveBatch(list);
        if (rs) {
            return R.ok(null, "保存行项目子流程信息成功！");
        } else {
            return R.fail("保存行项目子流程信息失败！");
        }
    }

    /**
     * @MethodName: deleteItemProcess
     * @Description: 删除行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:05
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "删除行项目子流程信息", notes = "删除行项目触发的子流程信息", httpMethod = "DELETE")
    @DeleteMapping("/itemProcess")
    public R deleteItemProcess(@RequestBody List<AcrcFormItemProcess> list) {
        boolean rs = acrcFormItemProcessService.removeBatchByIds(list);
        if (rs) {
            return R.ok(null, "删除行项目子流程信息成功！");
        } else {
            return R.fail("删除行项目子流程信息失败！");
        }
    }

    /**
     * @MethodName: matchDataByBatchNo
     * @Description: 对特定对账批次匹配数据
     * @Author: yangmingrui
     * @Date: 2024-3-6 20:37:03
     * @param: batchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "对特定对账批次匹配数据", notes = "对特定对账批次匹配数据", httpMethod = "PUT")
    @PutMapping("/matchBatch")
    public R matchDataByBatchNo(@RequestBody AcrcBatchForm batchForm) {
        String batchNo = batchForm.getBatchNo();
        boolean fromMaster = batchForm.isFromMaster();
        try {
            if (StringUtils.isNotEmpty(batchNo)) {
                List<String> msgList = new ArrayList<>();
                boolean rs = acrcBatchBizLogicService.matchDataByBatchNo(batchNo, msgList, true, null, null, false);
                if (rs) {
                    return R.ok(null, "对特定对账批次匹配数据成功！" + msgList);
                } else {
                    return R.fail("对特定对账批次匹配数据失败！" + msgList);
                }
            } else {
                return R.fail("对特定对账批次匹配数据失败，对账批次号为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("对特定对账批次{0}匹配数据报错，异常信息：{1}", batchNo, e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    @PutMapping("/batchMatch")
    public R batchBatch(@RequestBody BatchMatchParamVO params) {
        try {
            if (ObjectUtil.isNotEmpty(params)) {
                List<String> msgList = new ArrayList<>();
                params.setMsgList(msgList);
                boolean rs = acrcBatchBizLogicService.batchMatch(params);
                if (rs) {
                    return R.ok(null, "对特定对账批次匹配数据成功！");
                } else {
                    return R.fail("对特定对账批次匹配数据失败！");
                }
            } else {
                return R.fail("对特定对账批次匹配数据失败，对账批次号为空！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("对特定对账批次{0}匹配数据报错，异常信息：{1}", params, e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    /**
     * @MethodName: cancelProcess
     * @Description: 撤回并作废流程
     * @Author: yangmingrui
     * @Date: 2024/4/28 9:37
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @Log(title = "撤回并作废流程", businessType = BusinessType.DELETE)
    @ApiOperation(value = "撤回并作废流程", notes = "撤回并作废流程", httpMethod = "PUT")
    @PutMapping("/cancelProcess/{businessId}")
    public R<Boolean> cancelProcess(@ApiParam(value = "单据号") @PathVariable("businessId") String businessId) {
        try {
            //撤销前校验
            String checkMsg = acrcBatchFormService.checkForOpsProc(businessId);
            if (StringUtils.isNotEmpty(checkMsg)) {
                return R.fail(checkMsg);
            }

            //判断是否是通知开票流程，如果是，并且对账批次只是提交金税开票，则需要撤销提交金税开票成功后，再继续后续处理
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);

            // 价差流程时，标记价策数据标记删除
            if(SpreadConstant.PROC_TYPE.equals(commHead.getProcType())){
                diffFormSpreadRppiService.update(new LambdaUpdateWrapper<DiffFormSpreadRppi>()
                        .set(DiffFormSpreadRppi::getDeleteFlag, SpreadConstant.RPPI_DELETE_FLAG)
                        .eq(DiffFormSpreadRppi::getBusinessId, businessId));
            }

            String businessType = commHead.getBusinessType();
            String batchNo = commHead.getBatchNo();
            AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            int isSubmit = NumberUtil.nullToZero(head.getIsSubmit());
            int isDist = NumberUtil.nullToZero(head.getIsDistserNo());
            if(1 == isSubmit && 0 == isDist && AcrcProcTypeEnum.AR0801.getProcType().equals(businessType)){
                //如果是删除通知开票流程，并且批次状态只是提交，则需要调用接口删除已对账标记
                boolean revokeRs = sapWsService.deleteSapAcctMark(batchNo);
                if(revokeRs){
                    return acrcBatchFormService.cancelProcessHandle(businessId);
                }else{
                    return R.fail("撤销提交金税开票操作失败！");
                }
            }else {
                return acrcBatchFormService.cancelProcessHandle(businessId);
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("撤回并作废流程报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    @PostMapping("/writeoff/{batchNo}")
    public R writeoff(@ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo) {
        try {
            if (StringUtils.isEmpty(batchNo)) {
                return R.fail("对账批次号为空！");
            }


            boolean success = acrcBatchBizLogicService.handleWriteOff(
                    batchNo, false, false, true, null);

            if (success) {
                return R.ok(null, "成功！");
            } else {
                return R.fail("失败！");
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("对账批次writeoff{0}报错，异常信息：{1}", batchNo, e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    @PostMapping("/BatchBasisData/{batchNo}")
    public R<List<AcrcFormSapData>> getBatchBasisData(@ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo){
        AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
        List<AcrcFormSapData> sapList = sapDataService.queryFormSapData(batchNo, null);
        return R.ok(sapDataService.querySapBasisDataByBatch(head, sapList));
    }

    @PostMapping("/test/{batchNo}")
    public R<Boolean> batchDataChanged(@ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo){
        return R.ok(acrcBatchBizLogicService.batchDataChanged(batchNo));
    }

    @ApiOperation(value = "查询合并明细", notes = "查询票折合并明细数据", httpMethod = "GET")
    @GetMapping("/billMergeDetail/{batchNo}")
    public R<List<AcrcFormDiscountFee>> getMergeDetailByBatchNo(
            @ApiParam(name = "batchNo", value = "对账批次号", required = true)
            @PathVariable String batchNo) {
        return R.ok(acrcFormDiscountFeeService.getMergeDetailByBatchNo(batchNo));
    }

    @ApiOperation(value = "删除对账批次校验借贷项", notes = "删除对账批次数据", httpMethod = "GET")
    @GetMapping("/loanValid/{batchNo}")
    public R checkLoanDeleBatch(@ApiParam(value = "对账批次号") @PathVariable("batchNo") String batchNo) {
        //删除对账批次校验
        String checkMsg = acrcBatchFormService.checkLoanValid(batchNo);
        if (StringUtils.isNotEmpty(checkMsg)) {
            return R.ok(null, checkMsg);
        }
        return R.ok();
    }

    /**
     * @MethodName: mergeAcct
     * @Description: 合并对账
     * @Author: yangmingrui
     * @Date: 2025/5/12 22:08
     * @param: mergeAcctDataVO
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "合并对账", notes = "合并对账数据", httpMethod = "POST")
    @Log(title = "合并对账", businessType = BusinessType.UPDATE)
    @PostMapping("/mergeAcct")
    public R mergeAcct(@ApiParam(name = "head", value = "表头数据", required = true)
                                    @RequestBody MergeAcctDataVO mergeAcctDataVO) {
        try {
            //先判断后台Job是否正在处理
            String batchNo = BatchFormUtils.getBatchNoByBizId(mergeAcctDataVO.getBusinessId());
            if(MatchUtil.isJobLocked(batchNo)){
                return R.fail("后台Job正在处理对账数据，请稍后再试！");
            }else{
                webLockService.newOrRestoreBatchWebLock(batchNo);
            }

            RuleResultMsg rsMsg = acrcBatchBizLogicService.mergeAcct(mergeAcctDataVO);
            webLockService.deleteBatchWebLock(batchNo);
            if(CommonConstants.SUCCESS.equals(rsMsg.getEmType())){
                return R.ok(rsMsg.getEmMsg());
            }else{
                return R.fail(rsMsg.getEmMsg());
            }
        } catch (Exception e) {
            String msgTxt = MessageFormat.format("合并对账报错，异常信息：{0}", e.toString());
            log.error(msgTxt);
            return R.fail(msgTxt);
        }
    }

    @ApiOperation(value = "删除sapDele数据", notes = "删除sapDele数据", httpMethod = "DELETE")
    @DeleteMapping("/sapDeleData")
    public R deleteBatchForm(@RequestBody List<AcrcFormSapDataDele> input) {
        if(CollUtil.isNotEmpty(input)){
            sapDataDeleService.removeBatchByIds(input);
        }
        return R.ok();
    }

    @PostMapping("/updateStatus")
    public R updateStatus() {
        sapWsService.updateInvoiceStatus(null);
        return R.ok();
    }

    @PostMapping("/zgzdSubmit")
    public R zgzdSubmit() {
        sapWsService.zgzdSubmitToInvoice();
        return R.ok();
    }

}
