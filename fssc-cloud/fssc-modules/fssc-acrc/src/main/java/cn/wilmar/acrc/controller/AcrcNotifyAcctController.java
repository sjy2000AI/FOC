package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.dto.AcctDataCheckDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.AcctDataImportVO;
import cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcCustDataService;
import cn.wilmar.acrc.service.IAcrcFormNotifyAcctService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.CustomerDTO;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账controller
 * @date 2025/3/18 17:45
 */
@Api(tags = "通知对账流程controller")
@RestController
@RequestMapping("/notify-acct")
public class AcrcNotifyAcctController {

    private final IAcrcFormNotifyAcctService acrcFormNotifyAcctService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormRuleService ruleService;
    private final IAcrcCustDataService acrcCustDataService;


    @Autowired
    public AcrcNotifyAcctController(
            IAcrcFormNotifyAcctService acrcFormNotifyAcctService,
            IAcrcMdmService acrcMdmService,
            IAcrcFormRuleService ruleService,
            IAcrcCustDataService acrcCustDataService) {
        this.acrcFormNotifyAcctService = acrcFormNotifyAcctService;
        this.acrcMdmService = acrcMdmService;
        this.ruleService = ruleService;
        this.acrcCustDataService = acrcCustDataService;
    }

    @ApiOperation(value = "单据提交接口")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "通知对账流程手动提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody AcrcFormNotifyAcctVO acrcFormNotifyAcctVO) {
        if (StringUtils.isEmpty(acrcFormNotifyAcctVO.getHead().getBusinessType())) {
            acrcFormNotifyAcctVO.getHead().setBusinessType(AcrcProcTypeEnum.AR0202.getProcType());
            /*
             * #7776 手动发起通知对账流程，销售组织、事业部、客户校验是否存在生效的客户结算规则，若存在则允许提交，
             * 若不存在则提交报错：该客户未上线3.0，不允许发起通知对账流程
             */
            AcrcRuleForm ruleForm = ruleService.queryRuleFormByBusKey(acrcFormNotifyAcctVO.getHead().getSalesOrg(),
                    acrcFormNotifyAcctVO.getHead().getBu(),
                    acrcFormNotifyAcctVO.getHead().getCustomer());
            if(ObjectUtil.isEmpty(ruleForm)){
                throw new ServiceException("该客户未上线3.0，不允许发起通知对账流程");
            }
        }
        return R.ok(acrcFormNotifyAcctService.submitForm(acrcFormNotifyAcctVO, nodeType));
    }

    @ApiOperation(value = "单据保存接口(手动发起)")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "通知对账流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody AcrcFormNotifyAcctVO acrcFormNotifyAcctVO) {
        try {
            if (StringUtils.isEmpty(acrcFormNotifyAcctVO.getHead().getBusinessType())) {
                acrcFormNotifyAcctVO.getHead().setBusinessType(AcrcProcTypeEnum.AR0202.getProcType());
            }
            return R.ok(acrcFormNotifyAcctService.saveForm(acrcFormNotifyAcctVO, nodeType));
        } catch (Exception e) {
            throw new CustomException("通知对账单据保存失败！", e);
        }
    }

    /**
     * 根据单据号查询单据信息
     *
     * @param businessId 单据号
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO>
     * @author: zhanliangliang
     * @time: 2025/3/21 10:42
     */
    @ApiOperation(value = "根据单据号查询表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcFormNotifyAcctVO> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(acrcFormNotifyAcctService.getFormData(businessId));
    }

    /**
     * 加载销售组织
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.VkorgDTO>>
     * @author: zhanliangliang
     * @time: 2025/3/21 16:24
     */
    @ApiOperation(value = "查询所有销售组织")
    @GetMapping("/salesOrg")
    public R<List<VkorgDTO>> getSalesOrg() {
        return R.ok(acrcMdmService.queryVkorgBukrsInfo().values().stream().toList());
    }

    @ApiOperation(value = "查询所有事业部")
    @GetMapping("/businessUnit")
    public R<List<MasterData>> getBusinessUnit() {
        return R.ok(acrcMdmService.queryAllBu());
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部加载客户", notes = "按公司代码、销售组织、事业部加载客户", httpMethod = "GET")
    @GetMapping("/customerInfo")
    public R<List<CustomerDTO>> customerInfo(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                             @NotBlank(message = "{bukrs}{canNotEmpty}") @RequestParam("bukrs") String bukrs,
                                             @ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                             @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
                                             @ApiParam(name = "bu", value = "事业部", required = true)
                                             @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu) {
        return R.ok(ruleService.queryCustomerInfo(bukrs, salesOrg, bu));
    }

    @ApiOperation(value = "按公司代码、销售组织、事业部加载客户", notes = "按公司代码、销售组织、事业部加载客户", httpMethod = "GET")
    @GetMapping("/getCustomerInfo")
    public R<List<CustomerDTO>> getCustomerInfo(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                                @NotBlank(message = "{bukrs}{canNotEmpty}") @RequestParam("bukrs") String bukrs,
                                                @ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                                @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
                                                @ApiParam(name = "bu", value = "事业部", required = true)
                                                @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu) {
        return R.ok(ruleService.getCustomerInfo(bukrs, salesOrg, bu));
    }

    @ApiOperation(value = "是否结算")
    @GetMapping("/settlementFlag")
    public R<List<MasterData>> getSettlementFlag() {
        List<SysDictData> data = DictUtils.getDictCache(DictConstant.NOTIFY_ACCT_SETTLEMENT_FLAG);
        //将data转成List<MasterData>
        if (CollUtil.isNotEmpty(data)) {
            return R.ok(data.stream().map(item -> new MasterData(item.getDictValue(), item.getDictLabel())).toList());
        }
        return R.fail("未获取到[是否结算]下拉框数据！");
    }

    @ApiOperation(value = "对账数据上传校验是否有对账批次号")
    @PostMapping("/importAcctDataCheck")
    @Log(title = "通知对账流程对账数据上传", businessType = BusinessType.IMPORT)
    public R<AcctDataCheckDTO> importAcctDataCheck(@ApiParam(name = "file", value = "上传的excel文件", required = true)
                                                   @RequestParam("file") MultipartFile file,
                                                   @ApiParam(name = "salesOrg", value = "销售组织", required = true)
                                                   @NotBlank(message = "{salesOrg}{canNotEmpty}") @RequestParam("salesOrg") String salesOrg,
                                                   @ApiParam(name = "bu", value = "事业部", required = true)
                                                   @NotBlank(message = "{bu}{canNotEmpty}") @RequestParam("bu") String bu,
                                                   @ApiParam(name = "customer", value = "客户", required = true)
                                                   @NotBlank(message = "{customer}{canNotEmpty}") @RequestParam("customer") String customer,
                                                   @ApiParam(name = "businessId", value = "单据号", required = false)
                                                   @RequestParam(name = "businessId", required = false) String businessId,
                                                   @ApiParam(name = "fileType", value = "文件类型", required = false)
                                                   @RequestParam(name = "fileType", required = false) String fileType,
                                                   @ApiParam(name = "fileBussType", value = "文件业务类型", required = false)
                                                   @RequestParam(name = "fileBussType", required = false) String fileBussType) {
        // 检查模板是否正确
        acrcCustDataService.checkTemplateVersion(file, salesOrg, bu, customer, true);
        try {
            AcctDataCheckDTO result = acrcFormNotifyAcctService.checkAcctData(file, salesOrg, bu, customer);
            String batchNo = result.getBatchNo();
            String dataKey = result.getAcctDataKey();
            if (StringUtils.isNotEmpty(batchNo)) {
                //上传的对账数据存在对账批次信息
                return R.ok(result);
            } else {
                FileFormInfo fileFormInfo = new FileFormInfo();
                fileFormInfo.setBusinessId(businessId);
                fileFormInfo.setFileType(fileType);
                fileFormInfo.setFileBussType(fileBussType);
                ReturnMsg returnMsg = acrcFormNotifyAcctService.importAcctData(dataKey, salesOrg, bu, customer, fileFormInfo);
                if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                    return R.ok(result, MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_SUCCESS, returnMsg.getEmMessage()));
                } else {
                    return R.fail(result, returnMsg.getEmMessage());
                }
            }
        } catch (Exception e) {
            throw new CustomException("对账数据上传失败！", e);
        }
    }

    @ApiOperation(value = "对账数据上传")
    @PostMapping("/importAcctData")
    public R<Void> importAcctData(@Validated @RequestBody AcctDataImportVO acctDataImportVO) {
        ReturnMsg returnMsg = acrcFormNotifyAcctService.importAcctData(
                acctDataImportVO.getAcctDataKey(),
                acctDataImportVO.getSalesOrg(),
                acctDataImportVO.getBu(),
                acctDataImportVO.getCustomer(),
                acctDataImportVO.getFileFormInfo());
        if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
            return R.ok(null, MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_SUCCESS, returnMsg.getEmMessage()));
        } else {
            return R.fail(returnMsg.getEmMessage());
        }
    }

}
