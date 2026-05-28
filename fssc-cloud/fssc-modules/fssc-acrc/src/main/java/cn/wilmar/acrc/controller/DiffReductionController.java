package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.DiffFormReductionDto;
import cn.wilmar.acrc.domain.vo.DiffFormReductionVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IDiffFormReductionService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 扣费差异流程控制器
 * @date 2025/7/19 17:06
 */
@Api(tags = "扣费差异流程")
@RestController
@RequestMapping("/diffReduction")
public class DiffReductionController {

    private final IDiffFormReductionService diffFormReductionService;

    @Autowired
    public DiffReductionController(IDiffFormReductionService diffFormReductionService) {
        this.diffFormReductionService = diffFormReductionService;
    }

    @ApiOperation("查询扣费差异流程单据信息")
    @GetMapping("/info/{businessId}")
    public R<DiffFormReductionDto> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(diffFormReductionService.getFormData(businessId));
    }

    @ApiOperation(value = "单据提交接口")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "扣费差异流程提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody DiffFormReductionVO diffFormReductionVO) {
        if (StringUtils.isEmpty(diffFormReductionVO.getCommCcpHead().getBusinessType())) {
            diffFormReductionVO.getCommCcpHead().setBusinessType(AcrcProcTypeEnum.AR0702.getProcType());
        }
        return R.ok(diffFormReductionService.submitForm(diffFormReductionVO, nodeType));
    }

    @ApiOperation(value = "单据保存接口")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "扣费差异流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody DiffFormReductionVO diffFormReductionVO) {
        try {
            if (StringUtils.isEmpty(diffFormReductionVO.getCommCcpHead().getBusinessType())) {
                diffFormReductionVO.getCommCcpHead().setBusinessType(AcrcProcTypeEnum.AR0702.getProcType());
            }
            return R.ok(diffFormReductionService.saveForm(diffFormReductionVO, nodeType));
        } catch (Exception e) {
            throw new CustomException("扣费差异流程单据保存失败！", e);
        }
    }
}
