package cn.wilmar.mdm.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.domain.MasterData;
import cn.wilmar.mdm.service.IMdmSapCostCenterService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 成本中心接口
 * @date 2025/8/28 18:26
 */
@Api(tags = "成本中心接口")
@RestController
@RequestMapping("/costCenter")
public class MdmSapCostCenterController extends BaseController {

    private final IMdmSapCostCenterService costCenterService;

    @Autowired
    public MdmSapCostCenterController(IMdmSapCostCenterService costCenterService) {
        this.costCenterService = costCenterService;
    }

    @ApiOperation(value = "根据公司代码获取成本中心")
    @GetMapping("/listByCompanyCode/{companyCode}")
    public R<List<MasterData>> getByCompanyCode(@ApiParam("公司代码") @PathVariable("companyCode") String companyCode) {
        List<MdmSapCostCenter> costCenterList = costCenterService.getByCompanyCode(companyCode);
        List<MasterData> masterDataList = new ArrayList<>();
        if (CollUtil.isNotEmpty(costCenterList)) {
            masterDataList = costCenterList.stream()
                    .map(costCenter -> new MasterData(costCenter.getCostCenter(), costCenter.getCostCenterTxt()))
                    .toList();
        }
        return R.ok(masterDataList);
    }

    /**
     * 根据公司代码获取成本中心(内部调用，不对外提供的接口)
     *
     * @param companyCode 公司代码
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.mdm.api.domain.MdmSapCostCenter>>
     * @author: zhanliangliang
     * @time: 2025/8/29 14:09
     */
    @InnerAuth
    @GetMapping("/inner/listByCompanyCode/{companyCode}")
    public R<List<MdmSapCostCenter>> getByCompanyCodeInner(@PathVariable("companyCode") String companyCode) {
        return R.ok(costCenterService.getByCompanyCode(companyCode));
    }

    /**
     * 获取所有成本中心
     *
     * @return R
     */
    @InnerAuth
    @GetMapping("/inner/getAllCostCenter")
    public R<List<MdmSapCostCenter>> getAllCostCenter() {
        return R.ok(costCenterService.getAllCostCenter());
    }

    @GetMapping("/getFilteredCostCenter")
    public R<List<MdmSapCostCenter>> getFilteredCostCenter(@RequestParam("filter") String filter) {
        return R.ok(costCenterService.getFilteredCostCenter(filter));
    }

    @ApiOperation("根据成本中心代码查询成本中心信息（分页）")
    @RequiresPermissions("system:costcenter:query")
    @GetMapping("/byCostCenter")
    public TableDataInfo<MdmSapCostCenter> getByCostCenter(
            @ApiParam(value = "成本中心代码", required = true)
            @NotBlank(message = "成本中心代码不能为空")
            @RequestParam String costCenter) {

        startPage();
        return getDataTable(costCenterService.selectByCostCenter(costCenter));
    }

    @ApiOperation("根据成本中心描述模糊查询成本中心（分页）")
    @RequiresPermissions("system:costcenter:query")
    @GetMapping("/searchByDescription")
    public TableDataInfo<MdmSapCostCenter> searchByDescription(
            @ApiParam(value = "成本中心描述(支持模糊查询)", required = true)
            @RequestParam(required = false) String description) {

        startPage();
        return getDataTable(costCenterService.searchByCostCenterTxt(description));
    }

    @ApiOperation("根据公司代码查询成本中心信息（分页）")
    @RequiresPermissions("system:costcenter:query")
    @GetMapping("/byCompany")
    public TableDataInfo<MdmSapCostCenter> getByCompany(
            @ApiParam(value = "公司代码", required = true)
            @NotBlank(message = "公司代码不能为空")
            @RequestParam String companyCode) {

        startPage();
        return getDataTable(costCenterService.selectByCompany(companyCode));
    }
}
