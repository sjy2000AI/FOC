package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO;
import cn.wilmar.acrc.domain.dto.BrcrCostInfoDTO;
import cn.wilmar.acrc.service.IHandleFssc2FlowService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: Fssc2FlowController
 * @Description: 2.0流程处理Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-10-24 10:50
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-10-24 10:50
 * @Comments: 2.0流程处理Controller
 * @version: V1.0
 */
@RestController
@RequestMapping("/fssc2Flow")
@Api(tags = "2.0流程处理")
@Slf4j
public class Fssc2FlowController {

    private final IHandleFssc2FlowService handleFssc2FlowService;

    @Autowired
    public Fssc2FlowController(IHandleFssc2FlowService handleFssc2FlowService) {
        this.handleFssc2FlowService = handleFssc2FlowService;
    }

    @ApiOperation(value = "2.0报销单信息返回", httpMethod = "POST")
    @ExiLog(title = "FSSC2报销信息返回", type = InterfaceType.FSSC2_SERVICE)
    @PostMapping("/reimbProc")
    public R handleReimbProc(@ApiParam(name = "input", value = "2.0报销信息", required = true)
                      @RequestBody Fssc2ReimbInfo input) {
        return R.ok(handleFssc2FlowService.handleReimburseProc(input));
    }

    @ApiOperation(value = "查询CCP3可报销信息", httpMethod = "GET")
    @ExiLog(title = "查询CCP3可报销信息", type = InterfaceType.FSSC2_SERVICE)
    @GetMapping("/reimbLoanList/{reimbBusinessId}")
    public R<BrcrCostInfoDTO> findReimbLoanList(@ApiParam(name = "reimbBusinessId", value = "业务单号", required = true)
                                                    @PathVariable String reimbBusinessId) {
        return R.ok(handleFssc2FlowService.findReimbLoanList(reimbBusinessId));
    }

    @ApiOperation(value = "CCP3报销校验信息查询", httpMethod = "POST")
    @ExiLog(title = "CCP3报销校验信息查询", type = InterfaceType.FSSC2_SERVICE)
    @PostMapping("/reimbBrcrKeys")
    public R<BrcrCostInfoDTO> findReimbBrcrKeys(@ApiParam(name = "input", value = "2.0报销信息", required = true)
                                                @RequestBody List<BrcrCostDetailDTO> input) {
        return R.ok(handleFssc2FlowService.findReimbBrcrKeys(input));
    }

    @ApiOperation(value = "获取报销单url地址", httpMethod = "GET")
    @Log(title = "获取报销单url", businessType = BusinessType.OTHER)
    @GetMapping("/reimburse/url/{reimbBusinessId}/{formType}")
    public R<String> getReimbUrl(@ApiParam(name = "reimbBusinessId", value = "报销单号", required = true)
                                 @PathVariable String reimbBusinessId,
                                 @ApiParam(name = "formType", value = "表单类型", required = true)
                                 @PathVariable("formType") String formType) {
        // formType：待办-AcrcConstant.URL_TYPE_TODO或AcrcConstant.URL_TYPE_HIS-历史
        return R.ok(handleFssc2FlowService.getReimbUrl(reimbBusinessId, formType));
    }
}
