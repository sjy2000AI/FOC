package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapXkorg;
import com.ruoyi.system.domain.vo.mdm.MdmSapXkorgVO;
import com.ruoyi.system.service.IMdmSapXkorgService;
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
 * @ClassName: MdmSapXkorgController
 * @Description: SAP虚拟销售组织Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-03-01 15:38
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-01 15:38
 * @Comments: SAP虚拟销售组织Controller
 * @version: V1.0
 */
@Api(tags = "SAP产品组IDOC")
@Slf4j
@RestController
@RequestMapping("/mdmSapXkorg")
public class MdmSapXkorgController {

    @Autowired
    IMdmSapXkorgService mdmSapXkorgService;

    /**
     * @MethodName: getSapXkorg
     * @Description: 查询SAP虚拟销售组织信息
     * @Author: yangmingrui
     * @Date: 2024/3/1 15:45
     * @param: vkorg
     * @param: kunnr
     * @param: kunwe
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapXkorg>>
     */
    @ApiOperation(value = "查询SAP虚拟销售组织信息", notes = "根据filter查询SAP虚拟销售组织信息", httpMethod = "GET")
    @GetMapping("/xkorg")
    public R<List<MdmSapXkorg>> getSapXkorg(
            @ApiParam(value = "销售组织") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "客户") @RequestParam(value = "kunnr", required = false) String kunnr,
            @ApiParam(value = "送达方") @RequestParam(value = "kunwe", required = false) String kunwe) {
        try {
            if (StringUtils.isNotEmpty(vkorg) || StringUtils.isNotEmpty(kunnr) || StringUtils.isNotEmpty(kunwe)) {
                MdmSapXkorgVO filter = new MdmSapXkorgVO();
                filter.setVkorg(vkorg);
                filter.setKunnr(kunnr);
                filter.setKunwe(kunwe);
                return R.ok(mdmSapXkorgService.getSapXkorg(filter), "success");
            } else {
                return R.fail("查询SAP虚拟销售组织信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP虚拟销售组织信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getAll
     * @Description: 查询全部SAP虚拟销售组织信息
     * @Author: yangmingrui
     * @Date: 2024/3/1 15:46
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapXkorg>>
     */
    @ApiOperation(value = "查询全部SAP虚拟销售组织信息", notes = "根据filter查询SAP虚拟销售组织信息", httpMethod = "GET")
    @GetMapping("/xkorgAll")
    public R<List<MdmSapXkorg>> getAll() {
        try {
            return R.ok(mdmSapXkorgService.listAll(), "success");
        } catch (Exception e) {
            return R.fail("查询SAP虚拟销售组织信息异常：" + e.getMessage());
        }
    }
}
