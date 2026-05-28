package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import cn.wilmar.acrc.service.IContractRptService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: ContractReportController
 * @Description: 合同报表controller
 * @Author: yangmingrui
 * @CreateAt: 2025-08-23 10:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-23 10:49
 * @Comments: 合同报表服务
 * @version: V1.0
 */
@Api(tags = "合同报表服务")
@Slf4j
@RestController
@RequestMapping("/contract/report")
public class ContractReportController extends BaseController {

    private final IContractRptService contractRptService;

    @Autowired
    public ContractReportController(IContractRptService contractRptService) {
        this.contractRptService = contractRptService;
    }

    /**
     * @MethodName: getContractDeducitonRecordList
     * @Description: 查询合同条款扣费记录
     * @Author: yangmingrui
     * @Date: 2025/8/23 11:19
     * @param: filter
     * @return: com.ruoyi.common.core.web.page.TableDataInfo<cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord>
     */
    @ApiOperation(value = "查询合同条款扣费记录", httpMethod = "POST")
    @PostMapping("/deductionList")
    public TableDataInfo<ContractDeductionDto> getContractDeducitonRecordList(
            @RequestBody ContractDeductionFilterVO filter) {
        startPage();
        // List<AcrcRptContractDeductionRecord> list = contractRptService.getContractDeductionRecordList(filter);
        // List<ContractDeductionDto> list = acrcFormContractDeductDetailService.getContractDeductionRecordList(filter);
        List<ContractDeductionDto> list = contractRptService.searchContractDeductionRecordPage(filter);
        return getDataTable(list);
    }

    /**
     * @MethodName: exportContractDeducitonRecordList
     * @Description: 导出合同条款扣费记录
     * @Author: yangmingrui
     * @Date: 2025/8/23 11:23
     * @param: response
     * @param: filter
     */
    @ApiOperation(value = "导出合同条款扣费记录", httpMethod = "POST")
    @PostMapping("/deductionList/export")
    public void exportContractDeducitonRecordList(HttpServletResponse response,
                                                  @RequestBody ContractDeductionFilterVO filter) {
        // List<ContractDeductionDto> list = acrcFormContractDeductDetailService.getContractDeductionRecordList(filter);
        List<ContractDeductionDto> list = contractRptService.searchContractDeductionRecordPage(filter);
        ExcelUtil<ContractDeductionDto> util = new ExcelUtil<>(ContractDeductionDto.class);
        util.exportExcel(response, list, "合同条款扣费记录报表");
    }

    /**
     * @MethodName: getRebateRate
     * @Description: 自动获取单利达成坎级
     * @Author: yangmingrui
     * @Date: 2025/8/23 13:45
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO>
     */
    @ApiOperation(value = "自动获取返利达成坎级", httpMethod = "POST")
    @Log(title = "自动获取返利达成坎级", businessType = BusinessType.OTHER)
    @PostMapping("/autoRebateRate/{businessId}")
    public R<RebateAchievementDataDTO> getAutoRebateRate(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                         @PathVariable("businessId") String businessId,
                                                         @ApiParam(name = "data", value = "业务差异明细数据", required = true)
                                                         @RequestBody DiffFormBillItem data) {
        List<RebateAchievementDataDTO> list = contractRptService.getRebateRate(
                businessId, DiscountConstant.REBATE_RATE_TYPE_AUTO, data);
        if (CollUtil.isNotEmpty(list)) {
            return R.ok(list.getFirst());
        }
        return R.ok();
    }

    /**
     * @MethodName: getManualRebateRate
     * @Description: 手动获取返利达成坎级
     * @Author: yangmingrui
     * @Date: 2025/8/23 13:55
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO>>
     */
    @ApiOperation(value = "手动选择返利达成坎级", httpMethod = "POST")
    @PostMapping("/manualRebateRate/{businessId}")
    public R<List<RebateAchievementDataDTO>> getManualRebateRate(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                 @PathVariable("businessId") String businessId,
                                                                 @ApiParam(name = "data", value = "业务差异明细数据", required = true)
                                                                 @RequestBody DiffFormBillItem data) {
        return R.ok(contractRptService.getRebateRate(
                businessId, DiscountConstant.REBATE_RATE_TYPE_MANUAL, data));
    }

    @ApiOperation(value = "同步CCP2的合同条款报表数据", httpMethod = "POST")
    @PostMapping("/syncCcp2ContractReport")
    public R<String> syncCcp2ContractReport(@RequestBody ContractDeductionFilterVO filter) {
        contractRptService.syncCcp2ContractReportDate(filter);
        return R.ok(null, "同步成功");
    }
}
