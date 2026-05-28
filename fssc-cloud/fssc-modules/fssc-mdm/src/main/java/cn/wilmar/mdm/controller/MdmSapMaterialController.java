package cn.wilmar.mdm.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import cn.wilmar.mdm.service.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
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
 * @Package: cn.wilmar.mdm.controller
 * @ClassName: MdmSapMaterialController
 * @Description: SAP物料主数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-09-05 16:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-09-05 16:52
 * @Comments: SAP物料主数据Controller
 * @version: V1.0
 */
@Api(tags = "SAP物料主数据服务")
@Slf4j
@RestController
@RequestMapping("/material")
public class MdmSapMaterialController {

    private final IMdmSapMaterialAttrService  materialAttrService;
    private final IMdmMaterialMidClassService mdmMaterialMidClassService;
    private final IMdmMaterialBigClassService mdmMaterialBigClassService;
    private final IMdmSapMaterialHeadService mdmSapMaterialHeadService;
    private final IMdmSapMaterialSalesService mdmSapMaterialSalesService;

    @Autowired
    public MdmSapMaterialController(IMdmSapMaterialAttrService materialAttrService,
                                    IMdmMaterialMidClassService mdmMaterialMidClassService,
                                    IMdmMaterialBigClassService mdmMaterialBigClassService,
                                    IMdmSapMaterialHeadService mdmSapMaterialHeadService,
                                    IMdmSapMaterialSalesService mdmSapMaterialSalesService) {
        this.materialAttrService = materialAttrService;
        this.mdmMaterialMidClassService = mdmMaterialMidClassService;
        this.mdmMaterialBigClassService = mdmMaterialBigClassService;
        this.mdmSapMaterialHeadService = mdmSapMaterialHeadService;
        this.mdmSapMaterialSalesService = mdmSapMaterialSalesService;
    }

    /**
     * @MethodName: getMaterialAttrByList
     * @Description: 根据list查询SAP物料管理属性信息
     * @Author: yangmingrui
     * @Date: 2025/9/5 16:58
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.mdm.api.domain.MdmSapMaterialAttr>>
     *
     */
    @ApiOperation(value = "根据list查询SAP物料管理属性信息", httpMethod = "POST")
    @PostMapping("/matAttrByList")
    public R<List<MdmSapMaterialAttr>> getMaterialAttrByList(
            @RequestBody
            @ApiParam(name = "matnrList", value = "物料号列表", required = true) List<String> matnrList) {
        try {
            if (CollUtil.isNotEmpty(matnrList)) {
                return R.ok(materialAttrService.getMatAttrByList(matnrList), "Success");
            } else {
                return R.fail("查询SAP物料管理属性信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP物料管理属性信息异常：" + e.getMessage());
        }
    }

    /**
     * 根据物料编号查询物料管理属性
     * @param materialCode 物料编号
     * @return 物料管理属性列表
     */
    @ApiOperation("根据物料编号查询物料管理属性")
    @RequiresPermissions("system:sapmaterial:query")
    @GetMapping("/attr")
    public R<List<MdmSapMaterialAttr>> getAttrByMaterialCode(
            @ApiParam(value = "物料编号", required = true)
            @NotBlank(message = "物料编号不能为空")
            @RequestParam String materialCode) {
        return R.ok(materialAttrService.selectByMaterialCode(materialCode));
    }

    @ApiOperation("查询全部有效的物料中类")
    @GetMapping("/getAllMidClass")
    public R<List<MdmMaterialMidClass>> getAllMidClass() {
        return R.ok(mdmMaterialMidClassService.listAll());
    }

    @ApiOperation(value = "查询物料大类（含中类关系）数据", httpMethod = "get")
    @GetMapping("/bigAndMidClass")
    public R<List<MdmMaterialBigClassVo>> getMaterialBigClass(@ApiParam(value = "物料大类编码", required = false)
                                                              @RequestParam String bigClassCode) {
        return R.ok(mdmMaterialBigClassService.getMaterialBigClass(bigClassCode));
    }

    @ApiOperation(value = "根据物料产线（产品组）查询物料大类数据", httpMethod = "get")
    @GetMapping("/bigClassBySpart")
    public R<List<MdmMaterialBigClassVo>> getMaterialBigClassBySpart(@ApiParam(value = "物料产线（产品组）", required = true)
                                                                     @NotBlank(message = "物料产线（产品组）不能为空")
                                                                     @RequestParam String spart) {
        List<MdmMaterialBigClassVo> output = mdmSapMaterialHeadService.getMaterialBigClassBySpart(spart);
        if (CollUtil.isEmpty(output)) {
            return R.ok(mdmMaterialBigClassService.getMaterialBigClass(null));
        }
        return R.ok(output);
    }

    @ApiOperation(value = "根据销售组织查询SAP物料", httpMethod = "GET")
    @GetMapping("/getByVkOrg")
    public R<List<MdmSapMaterialHead>> getByVkOrg(@RequestParam("vkorg") String vkorg) {
        return R.ok(mdmSapMaterialSalesService.getByVkOrg(vkorg));
    }
}
