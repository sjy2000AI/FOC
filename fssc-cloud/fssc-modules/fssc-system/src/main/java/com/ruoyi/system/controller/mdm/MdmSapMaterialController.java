package com.ruoyi.system.controller.mdm;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.service.IMdmSapMaterialHeadService;
import com.ruoyi.system.service.IMdmSapMaterialUnitService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller.mdm
 * @ClassName: MdmSapMaterialController
 * @Description: SAP物料主数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-03-20 10:12
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-20 10:12
 * @Comments: SAP物料主数据Controller
 * @version: V1.0
 */
@Api(tags = "SAP物料主数据服务")
@Slf4j
@RestController
@RequestMapping("/mdmMat")
public class MdmSapMaterialController {

    @Autowired
    IMdmSapMaterialHeadService mdmSapMaterialHeadService;
    @Autowired
    IMdmSapMaterialUnitService mdmSapMaterialUnitService;

    /**
     * @MethodName: getMdmSapMaterialHead
     * @Description: 查询SAP销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialHead>>
     */
    @ApiOperation(value = "查询SAP销售订单抬头信息", notes = "根据filter查询SAP销售订单抬头信息", httpMethod = "GET")
    @GetMapping("/matHead/{matnr}")
    public R<List<MdmSapMaterialHead>> getMdmSapMaterialHead(
            @ApiParam(value = "物料号") @PathVariable(value = "matnr", required = false) String matnr) {
        try {
            if (StringUtils.isNotEmpty(matnr)) {
                MdmSapMaterialHead filter = new MdmSapMaterialHead();
                filter.setMatnr(matnr);
                return R.ok(mdmSapMaterialHeadService.getMdmSapMaterial(filter), "Success");
            } else {
                return R.fail("查询SAP物料抬头信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            log.error("查询SAP物料抬头信息失败", e);
            return R.fail("查询SAP物料抬头信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getMdmSapMaterialHeadByList
     * @Description: 根据list查询SAP物料抬头信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialHead>>
     */
    @ApiOperation(value = "根据list查询SAP物料抬头信息", notes = "根据list查询SAP物料抬头信息", httpMethod = "POST")
    @PostMapping("/matHeadByList")
    public R<List<MdmSapMaterialHead>> getMdmSapMaterialHeadByList(
            @RequestBody
            @ApiParam(name = "matnrList", value = "物料号列表", required = true) List<String> matnrList) {
        try {
            if (CollUtil.isNotEmpty(matnrList)) {
                return R.ok(mdmSapMaterialHeadService.getMdmSapMaterialByList(matnrList), "Success");
            } else {
                return R.fail("查询SAP物料抬头信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP物料抬头信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getMdmSapMaterialUnit
     * @Description: 查询SAP物料计量单位信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialUnit>>
     */
    @ApiOperation(value = "查询SAP物料计量单位信息", notes = "根据filter查询SAP物料计量单位信息", httpMethod = "GET")
    @GetMapping("/matUnit/{matnr}")
    public R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnit(
            @ApiParam(value = "物料号") @PathVariable(value = "matnr", required = false) String matnr) {
        try {
            if (StringUtils.isNotEmpty(matnr)) {
                MdmSapMaterialUnit filter = new MdmSapMaterialUnit();
                filter.setMatnr(matnr);
                return R.ok(mdmSapMaterialUnitService.getMdmSapMaterialUnit(filter), "Success");
            } else {
                return R.fail("查询SAP物料计量单位信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            log.error("查询SAP物料计量单位信息失败", e);
            return R.fail("查询SAP物料计量单位信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getMdmSapMaterialUnitByList
     * @Description: 根据list查询SAP物料计量单位信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialUnit>>
     */
    @ApiOperation(value = "根据list查询SAP物料计量单位信息", notes = "根据list查询SAP物料计量单位信息", httpMethod = "POST")
    @PostMapping("/matUnitByList")
    public R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnitByList(
            @RequestBody
            @ApiParam(name = "matnrList", value = "物料号列表", required = true) List<String> matnrList) {
        try {
            if (CollUtil.isNotEmpty(matnrList)) {
                return R.ok(mdmSapMaterialUnitService.getMdmSapMaterialUnitByList(matnrList), "Success");
            } else {
                return R.fail("查询SAP物料计量单位信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP物料计量单位信息异常：" + e.getMessage());
        }
    }

    @ApiOperation("根据物料编号查询物料主数据")
    @RequiresPermissions("system:sapmaterial:query")
    @GetMapping("/head")
    public R<List<MdmSapMaterialHead>> getHeadByMatnr(
            @ApiParam(value = "物料编号", required = true)
            @NotBlank(message = "物料编号不能为空")
            @RequestParam String matnr) {
        return R.ok(mdmSapMaterialHeadService.selectByMatnr(matnr));
    }

    @ApiOperation("根据物料编号查询物料单位数据")
    @RequiresPermissions("system:sapmaterial:query")
    @GetMapping("/unit")
    public R<List<MdmSapMaterialUnit>> getUnitByMatnr(
            @ApiParam(value = "物料编号", required = true)
            @NotBlank(message = "物料编号不能为空")
            @RequestParam String matnr) {
        return R.ok(mdmSapMaterialUnitService.selectByMatnr(matnr));
    }

    @ApiOperation("查询物料主数据")
    @GetMapping("/head/list")
    public R<List<MdmSapMaterialHead>> getHeadList(@NotBlank(message = "查询条件不能为空") @RequestParam("keyword") String keyword) {
        return R.ok(mdmSapMaterialHeadService.getHeadList(keyword));
    }
}
