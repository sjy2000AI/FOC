package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapOrderReason;
import com.ruoyi.system.service.IMdmSapOrderReasonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller.mdm
 * @ClassName: MdmSapOrderReasonController
 * @Description: SAP订单原因controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-22 15:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-22 15:19
 * @Comments: SAP订单原因controller
 * @version: V1.0
 */
@Api(tags = "SAP订单原因")
@Slf4j
@RestController
@RequestMapping("/mdmSapOrderReason")
public class MdmSapOrderReasonController {

    @Autowired
    IMdmSapOrderReasonService mdmSapOrderReasonService;

    /**
     * @MethodName: getSapOrderReason
     * @Description: 查询SAP订单原因信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:27
     * @param: augru
     * @param: yx
     * @param: yxjd
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderReason>>
     */
    @ApiOperation(value = "查询SAP订单原因信息", notes = "根据filter查询SAP订单原因信息", httpMethod = "GET")
    @GetMapping("/orderReason")
    public R<List<MdmSapOrderReason>> getSapOrderReason(
            @ApiParam(value = "订单原因") @RequestParam(value = "augru", required = false) String augru,
            @ApiParam(value = "营销公司可选") @RequestParam(value = "yx", required = false) int yx,
            @ApiParam(value = "营销公司借贷可选") @RequestParam(value = "yxjd", required = false) int yxjd
    ) {
        try {
            if(StringUtils.isNotEmpty(augru)){
                MdmSapOrderReason filter = new MdmSapOrderReason();
                filter.setAugru(augru);
                filter.setYx(yx);
                filter.setYxjd(yxjd);
                return R.ok(mdmSapOrderReasonService.getSapOrderReason(filter), "success");
            }else{
                return R.fail("查询SAP订单原因信息失败：参数为空");
            }

        } catch (Exception e) {
            return R.fail("查询SAP订单原因信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: listAll
     * @Description: 查询全部SAP订单原因信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:27
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderReason>>
     */
    @ApiOperation(value = "查询全部SAP订单原因信息", notes = "查询全部SAP订单原因信息", httpMethod = "GET")
    @GetMapping("/orderReasonAll")
    public R<List<MdmSapOrderReason>> listAll() {
        try {
            return R.ok(mdmSapOrderReasonService.listAll(), "success");
        } catch (Exception e) {
            return R.fail("查询全部SAP订单原因信息异常：" + e.getMessage());
        }
    }
}
