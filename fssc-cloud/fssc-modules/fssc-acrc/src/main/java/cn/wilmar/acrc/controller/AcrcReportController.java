package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.dto.AcrcBatchData;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.service.IAcrcCustDataService;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IAcrcRptService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账模块报表相关的controller
 * @date 2024/4/26 10:26
 */
@Api(tags = "对账模块报表相关")
@RestController
@Slf4j
@RequestMapping("/report")
public class AcrcReportController {

    private final IAcrcRptService acrcRptService;

    private final IAcrcFormRuleBasisService acrcFormRuleBasisService;

    private final IAcrcMdmService mdmService;

    private final IAcrcCustDataService custDataService;

    @Autowired
    public AcrcReportController(IAcrcRptService acrcRptService,
                                IAcrcFormRuleBasisService acrcFormRuleBasisService,
                                IAcrcMdmService mdmService,
                                IAcrcCustDataService custDataService) {
        this.acrcRptService = acrcRptService;
        this.acrcFormRuleBasisService = acrcFormRuleBasisService;
        this.mdmService = mdmService;
        this.custDataService = custDataService;
    }

    @ApiOperation(value = "查询对账数据")
    @PostMapping("/batch-form")
    public R<AcrcBatchData> getAcrcBatchForm(@RequestBody Map<String, MultiVauleFilterVo> filter) {
        return R.ok(acrcRptService.listAcrcBatchData(filter));
    }

    @ApiOperation(value = "根据输入的客户代码或者名称模糊查询客户信息")
    @GetMapping("/customer/list")
    public R<List<MasterData>> getCustomerInfo(@ApiParam(value = "输入的客户代码或者客户名称")
                                               @RequestParam String filter) {
        return R.ok(acrcFormRuleBasisService.getCustomer(filter));
    }

    @ApiOperation(value = "根据输入的客户代码或者名称模糊查询客户信息")
    @GetMapping("/customer/queryCustomerByGrpOrSystem")
    public R<List<MasterData>> queryCustomerByGrpOrSystem(@ApiParam(value = "集团")
                                                          @RequestParam(required = false) String grp,
                                                          @ApiParam(value = "系统编码")
                                                          @RequestParam(required = false) String system,
                                                          @ApiParam(value = "输入的客户代码或者客户名称")
                                                          @RequestParam String filter) {
        return R.ok(acrcFormRuleBasisService.getCustomer(grp, system, filter));
    }

    @ApiOperation(value = "查询对账开票规则中的所有系统")
    @GetMapping("/system/list")
    public R<List<MasterData>> getSystemInfo() {
        return R.ok(acrcFormRuleBasisService.getAllSystem());
    }

    @ApiOperation(value = "查询对账开票规则中的所有集团")
    @GetMapping("/group/list")
    public R<List<String>> getGroupInfo() {
        return R.ok(acrcFormRuleBasisService.getAllGroup());
    }

    @ApiOperation(value = "查询对账状态")
    @GetMapping("/match-status/list")
    public R<List<MasterData>> getSourceType() {
        Map<String, String> acctDataSource = mdmService.loadDictDataMap(DictConstant.ACCT_DATA_SOURCE);
        List<MasterData> masterDataList = new ArrayList<>();
        if (!acctDataSource.isEmpty()) {
            acctDataSource.forEach((key, value) -> {
                MasterData masterData = new MasterData();
                masterData.setValue(key);
                masterData.setLabel(value);
                masterDataList.add(masterData);
            });
        }
        return R.ok(masterDataList);
    }

    /**
     * @MethodName: getDeleReason
     * @Description: 获取标记删除原因
     * @Author: yangmingrui
     * @Date: 2025/5/6 9:45
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>>
     */
    @ApiOperation(value = "获取标记删除原因", httpMethod = "GET")
    @GetMapping("/deleteReason")
    public R<Map<String, List<DicDataDto>>> getDeleReason() {
        return R.ok(DictUtil.getDicData(DictConstant.ACRC_RPT_DELE_REASON));
    }

    @ApiOperation(value = "标记删除未对账客户数据", httpMethod = "POST")
    @Log(title = "标记删除未对账客户数据", businessType = BusinessType.UPDATE)
    @RequiresPermissions("acrc:acctData:mktMarkDele")
    @PostMapping("/markDelete")
    public R<String> markDelete(@RequestBody AcrcBatchData data){
        try {
            //校验数据
            String checkStr = acrcRptService.checkMarkDeleteData(data);
            if(StringUtils.isNotEmpty(checkStr)){
                return R.fail(checkStr);
            }
            String markDeleReason = data.getMarkDeleteReason();
            if(custDataService.markDeleRptCustData(markDeleReason, data.getUnAcctMktList())){
                return R.ok(MessageUtil.getMessage(MessageConstant.ACRC_RPT_MARK_DELE_SUCCESS));
            }else{
                return R.fail(MessageUtil.getMessage(MessageConstant.ACRC_RPT_MARK_DELE_FAILED));
            }
        } catch (Exception e) {
            String errorInfo = MessageUtil.getMessage(MessageConstant.ACRC_RPT_MARK_DELE_EXCEPTION);
            log.error(errorInfo, e);
            return R.fail(errorInfo);
        }
    }

    @ApiOperation(value = "恢复标记删除的未对账客户数据", httpMethod = "POST")
    @Log(title = "恢复标记删除客户数据", businessType = BusinessType.UPDATE)
    @RequiresPermissions("acrc:acctData:mktRecover")
    @PostMapping("/recoverData")
    public R recoverMarkDeleteData(@RequestBody AcrcBatchData data){
        try {
            //校验数据
            String checkStr = acrcRptService.checkRecoverData(data);
            boolean validateConfirmMsg = data.isValidateConfirmMsg();
            if(validateConfirmMsg){
                return R.ok(checkStr);
            } else if(StringUtils.isNotEmpty(checkStr)){
                return R.fail(checkStr);
            }
            if(acrcRptService.recoverData(data)){
                return R.ok(MessageUtil.getMessage(MessageConstant.ACRC_RPT_RECOVER_SUCCESS));
            }else{
                return R.fail(MessageUtil.getMessage(MessageConstant.ACRC_RPT_RECOVER_FAILED));
            }
        } catch (Exception e) {
            String errorInfo = MessageUtil.getMessage(MessageConstant.ACRC_RPT_RECOVER_FAILED);
            log.error(errorInfo, e);
            return R.fail(errorInfo);
        }
    }

}
