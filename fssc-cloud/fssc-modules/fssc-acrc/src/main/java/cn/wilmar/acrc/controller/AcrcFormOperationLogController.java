package cn.wilmar.acrc.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormOperationLog;
import cn.wilmar.acrc.service.IAcrcFormOperationLogService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcFormOperationLogController
 * @Description: 操作日志Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-28 21:23
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-28 21:23
 * @Comments: 操作日志Controller
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrcOperateLog")
@Api(tags = "操作日志信息")
@Slf4j
public class AcrcFormOperationLogController extends BaseController {

    @Autowired
    IAcrcFormOperationLogService acrcFormOperationLogService;

    /**
     * @MethodName: saveOperationLog
     * @Description: 保存操作日志
     * @Author: yangmingrui
     * @Date: 2024/3/7 21:03
     * @param: operationLog
     * @return: boolean
     */
    @ApiOperation(value = "保存操作日志", notes = "保存操作日志", httpMethod = "POST")
    @PostMapping("/log")
    R<Boolean> saveOperationLog(@RequestBody AcrcFormOperationLog operationLog) {
        BatchFormUtils.saveOperationLog(operationLog);
        return R.ok(true, "Success");
    }

    /**
     * @MethodName: getOperationLog
     * @Description: 查询操作日志信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 21:03
     * @param: businessId
     * @param: salesOrg
     * @param: cust
     * @param: bu
     * @return: boolean
     */
    @ApiOperation(value = "查询操作日志信息", notes = "根据filter查询操作日志信息", httpMethod = "GET")
    @GetMapping("/log")
    public R<List<AcrcFormOperationLog>> getOperationLog(
            @ApiParam(value = "业务单号") @RequestParam(value = "businessId", required = false) String businessId,
            @ApiParam(value = "销售组织") @RequestParam(value = "salesOrg", required = false) String salesOrg,
            @ApiParam(value = "客户") @RequestParam(value = "cust", required = false) String cust,
            @ApiParam(value = "事业部") @RequestParam(value = "bu", required = false) String bu) {
        if (StringUtils.isNotEmpty(businessId) || StringUtils.isNotEmpty(salesOrg)
                || StringUtils.isNotEmpty(cust) || ObjectUtil.isNotEmpty(bu)) {
            AcrcFormOperationLog filter = new AcrcFormOperationLog();
            //业务单号
            filter.setBusinessId(businessId);
            //销售组织
            filter.setSalesOrg(salesOrg);
            //客户
            filter.setCustomer(cust);
            //事业部
            filter.setBu(bu);
            return R.ok(acrcFormOperationLogService.queryOperationLog(filter), "Success");
        } else {
            return R.fail("查询操作日志信息失败，查询条件为空！");
        }
    }

    /**
     * 分页查询操作日志列表
     * @param businessId 业务单号
     * @param batchNo 批次号
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询操作日志", notes = "支持业务单号和批次号筛选", httpMethod = "GET")
    @RequiresPermissions("system:formoperationlog:query")
    @GetMapping("/log/page")
    public TableDataInfo<AcrcFormOperationLog> selectLogPageList(
            @ApiParam(value = "业务单号") @RequestParam(required = false) String businessId,
            @ApiParam(value = "批次号") @RequestParam(required = false) String batchNo) {

        // 参数校验
        if (StringUtils.isEmpty(businessId) && StringUtils.isEmpty(batchNo)) {
            throw new ServiceException("业务单号和对账批次号不能同时为空");
        }

        startPage();
        return getDataTable(acrcFormOperationLogService.selectLogList(businessId, batchNo));
    }
}
