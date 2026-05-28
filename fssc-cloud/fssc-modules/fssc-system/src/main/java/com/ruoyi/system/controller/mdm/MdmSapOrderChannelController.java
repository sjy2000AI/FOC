package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;
import com.ruoyi.system.service.IMdmSapOrderChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller.mdm
 * @ClassName: MdmSapOrderChannelController
 * @Description: SAP订单渠道Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-02-20 18:36
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-02-20 18:36
 * @Comments: SAP订单渠道Controller
 * @version: V1.0
 */
@Api(tags = "SAP订单渠道")
@Slf4j
@RestController
@RequestMapping("/mdmSapOrderChannel")
public class MdmSapOrderChannelController {

    private final IMdmSapOrderChannelService sapOrderChannelService;

    @Autowired
    public MdmSapOrderChannelController(IMdmSapOrderChannelService sapOrderChannelService) {
        this.sapOrderChannelService = sapOrderChannelService;
    }

    /**
     * @MethodName: listAll
     * @Description: 查询全部SAP订单渠道信息
     * @Author: yangmingrui
     * @Date: 2025/2/21 8:44
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapOrderChannel>>
     */
    @ApiOperation(value = "查询全部SAP订单渠道信息", notes = "查询全部SAP订单渠道信息", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<MdmSapOrderChannel>> listAll() {
        try {
            return R.ok(sapOrderChannelService.listAll(), "success");
        } catch (Exception e) {
            return R.fail("查询全部SAP订单渠道信息异常：" + e.getMessage());
        }
    }
}
