package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.service.IOutputInvoiceService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.text.MessageFormat;
import java.util.List;

/**
 * @Description: CCP3.0表头接口
 * @Author: xinpu
 * @Date: 2023-12-26 09:11
 * @Version: v1.0
 **/
@Api(tags = "CCP3.0表头接口")
@RestController
@RequestMapping("head")
public class HeadController {
    private final ICommCcpHeadService headService;
    private final IAcrcMdmService acrcMdmService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IOutputInvoiceService outputInvoiceService;

    @Autowired
    public HeadController(ICommCcpHeadService headService,
                          IAcrcMdmService acrcMdmService,
                          IDiffFormBatchHeadService diffFormBatchHeadService, @Qualifier("outputInvoiceServiceImpl") IOutputInvoiceService outputInvoiceService) {
        this.headService = headService;
        this.acrcMdmService = acrcMdmService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.outputInvoiceService = outputInvoiceService;
    }

    @ApiOperation(value = "新增表头数据", httpMethod = "POST")
    @PostMapping
    public R create(@ApiParam(name = "head", value = "表头数据", required = true)
                    @RequestBody @Validated CommCcpHead head) {
        if (headService.save(head)) {
            // 单据：{0}表头数据新建成功
            return R.ok(null, "保存成功");
        } else {
            // 单据：{0}表头数据新建失败
            return R.fail("保存表头数据失败");
        }
    }

    @ApiOperation(value = "根据业务单号删除表头数据", httpMethod = "DELETE")
    @DeleteMapping("/{businessId}")
    public R delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                    @NotBlank(message = "业务单号为空，不能删除表头数据！")
                    @PathVariable(value = "businessId") String businessId) {
        if (headService.delHeadByBusinessId(businessId)) {
            // 单据：{0}表头数据删除成功
            return R.ok(null, MessageFormat.format("删除表头数据成功，业务单号为：{0}", businessId));
        }
        // 单据：{0}表头数据删除失败
        return R.fail("删除表头数据失败！");
    }

    @ApiOperation(value = "修改表头数据", httpMethod = "PUT")
    @PutMapping
    public R update(@ApiParam(name = "head", value = "表头数据", required = true)
                    @RequestBody @Validated CommCcpHead head) {
        if (headService.updateById(head)) {
            // 单据：{0}表头数据更新成功
            return R.ok(null, "更新表头数据成功！");
        } else {
            // 单据：{0}表头数据更新失败
            return R.fail("更新表头数据失败！");
        }
    }

    @ApiOperation(value = "根据业务单号查询表头数据", httpMethod = "GET")
    @GetMapping("/{businessId}")
    public R<CommCcpHead> search(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                 @NotBlank(message = "业务单号为空，不能查询表头数据！")
                                 @PathVariable(value = "businessId") String businessId) {
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        if (head == null) {
            // 单据：{0}表头数据查询失败
            String msgTxt = MessageFormat.format("查询单据:{0}的表头数据失败！", businessId);
            return R.fail(msgTxt);
        } else {
            SysUser sysUser = acrcMdmService.querySysUser(head.getCreateBy());
            if (ObjectUtil.isNotEmpty(sysUser)) {
                head.setCreateByTxt(sysUser.getUserFullName());
            }
            head.setDiffFormBatchHead(diffFormBatchHeadService.searchBatchHead(businessId));
            return R.ok(head, "查询表头数据成功！");
        }
    }

    @ApiOperation(value = "获取合并对账数据", httpMethod = "POST")
    @PostMapping("/mergeAcctData")
    public R<List<CommCcpHead>> mergeAcctData(@ApiParam(name = "head", value = "表头数据", required = true)
                    @RequestBody CommCcpHead head) {
        return R.ok(headService.getMergeAcctData(head));
    }

    @ApiOperation(value = "查询开票要求和业务订单号列表", httpMethod = "GET")
    @GetMapping("/getRequireAndBizOrderList")
    public R<InvoiceRequireDTO> getRequireAndBizOrderList(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                             @NotBlank(message = "业务单号为空，不能查询表头数据！")
                                                             @RequestParam(value = "businessId") String businessId) {
        return R.ok(outputInvoiceService.getRequireAndBizOrderList(businessId));
    }
}
