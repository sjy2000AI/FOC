package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.MdmSapDivision;
import com.ruoyi.system.service.IMdmSapDivisionService;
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
 * @Package: com.ruoyi.system.controller
 * @ClassName: MdmSapDivisionController
 * @Description: SAP产品组Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 17:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 17:52
 * @Comments: SAP产品组Controller
 * @version: V1.0
 */
@Api(tags = "SAP产品组IDOC")
@Slf4j
@RestController
@RequestMapping("/mdmSapDivision")
public class MdmSapDivisionController {

    @Autowired
    IMdmSapDivisionService mdmSapDivisionService;

    /**
     * @MethodName: getSapDivision
     * @Description: 查询SAP产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 18:01
     * @param: spart
     * @param: vtext
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDivision>>
     */
    @ApiOperation(value = "查询SAP产品组信息", notes = "根据filter查询SAP产品组信息", httpMethod = "GET")
    @GetMapping("/division")
    public R<List<MdmSapDivision>> getSapDivision(
            @ApiParam(value = "产品组") @RequestParam(value = "spart", required = false) String spart,
            @ApiParam(value = "产品组描述") @RequestParam(value = "vtext", required = false) String vtext) {
        try {
            if (StringUtils.isNotEmpty(spart) || StringUtils.isNotEmpty(vtext)) {
                MdmSapDivision filter = new MdmSapDivision();
                filter.setSpart(spart);
                filter.setVtext(vtext);
                return R.ok(mdmSapDivisionService.getSapDivision(filter), "success");
            } else {
                return R.fail("查询SAP产品组信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP产品组信息异常：" + e.getMessage());
        }
    }

    @ApiOperation(value = "查询SAP产品组信息", notes = "根据filter查询SAP产品组信息", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<MdmSapDivision>> list(
            @ApiParam(value = "产品组") @RequestParam(value = "spart", required = false) String spart,
            @ApiParam(value = "产品组描述") @RequestParam(value = "vtext", required = false) String vtext) {
        try {
            if (StringUtils.isNotEmpty(spart) || StringUtils.isNotEmpty(vtext)) {
                MdmSapDivision filter = new MdmSapDivision();
                filter.setSpart(spart);
                filter.setVtext(vtext);
                return R.ok(mdmSapDivisionService.listSapDivision(filter), "success");
            } else {
                return R.fail("查询SAP产品组信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP产品组信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getAll
     * @Description: 查询全部SAP产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:13
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDivision>>
     */
    @ApiOperation(value = "查询全部SAP产品组信息", notes = "根据filter查询SAP产品组信息", httpMethod = "GET")
    @GetMapping("/divisionAll")
    public R<List<MdmSapDivision>> getAll() {
        try {
            return R.ok(mdmSapDivisionService.listAll(), "success");
        } catch (Exception e) {
            return R.fail("查询SAP产品组信息异常：" + e.getMessage());
        }
    }

}
