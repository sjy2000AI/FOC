package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 业务表头接口
 * @Author: xinpu
 * @Date: 2024-02-01 13:17
 * @Version: v1.0
 **/
@Api(tags = "业务表头接口")
@RestController
@RequestMapping("businessHead")
public class BusinessHeadController extends BaseController {
    // 处理无法匹配流程服务
    private final IDiffFormBatchHeadService batchHeadService;
    @Autowired
    public BusinessHeadController(IDiffFormBatchHeadService batchHeadService) {
        this.batchHeadService = batchHeadService;
    }

    @ApiOperation(value = "更新对账流程业务表头数据", httpMethod = "PUT")
    @PutMapping
    public R<Boolean> updateBusinessHead(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                @RequestBody @Validated DiffFormBatchHead data) {
        if (batchHeadService.updateById(data)) {
            return R.ok(true, MessageUtil.getMessage("saveSuccess"));
        } else {
            return R.fail(MessageUtil.getMessage("saveFailed"));
        }
    }

    @ApiOperation(value = "查询业务对账表头数据", httpMethod = "GET")
    @GetMapping("/{businessId}")
    public R<DiffFormBatchHead> searchBusinessHead(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                   @PathVariable("businessId") String businessId) {
        DiffFormBatchHead diffFormBatchHead = batchHeadService.searchBatchHead(businessId);
        if (ObjectUtil.isNull(diffFormBatchHead)) {
            return R.ok(new DiffFormBatchHead());
        }
        return R.ok(diffFormBatchHead);
    }
}