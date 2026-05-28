package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.service.IMdmSapBukrsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.controller
 * @className: MdmSapBukrsController
 * @description: 接收公司代码主数据
 * @author: guofeng5
 * @createAt: 2024-01-15 13:27
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-15 13:27
 * @comments: 接收公司代码主数据
 * @version: V1.0
 */
@Api(tags = "公司代码主数据")
@Slf4j
@RestController
@RequestMapping("/bukrs")
public class MdmSapBukrsController {

    @Autowired
    IMdmSapBukrsService bukrsService;

    @ApiOperation(value = "保存公司代码主数据")
    @PostMapping
    public R<Integer> receiveBukrs(@RequestBody Map<String, List<MdmSapBukrs>> bukrs) {
        if (null != bukrs && bukrs.containsKey("IT_COMPANY")) {
            //批量保存数据
            return R.ok(bukrsService.saveOrUpdate(bukrs.get("IT_COMPANY")));
        }
        return R.fail("传入的公司代码数据为空！");
    }

    @ApiOperation(value = "查询所有公司代码主数据")
    @GetMapping("/list/all")
    public R<List<MdmSapBukrs>> getAllCompanies() {
        return R.ok(bukrsService.listAll());
    }

    @ApiOperation(value = "模糊查询公司代码主数据")
    @GetMapping("/getFilteredCompanies")
    public R<List<MdmSapBukrs>> getFilteredCompanies(@RequestParam("filter") String filter) {
        return R.ok(bukrsService.getFilteredCompanies(filter));
    }

    @ApiOperation(value = "查询所有上线了SAP的公司代码主数据")
    @GetMapping("/list/sap-online")
    public R<List<MdmSapBukrs>> getSapCompanies() {
        List<MdmSapBukrs> list = bukrsService.listAll();
        return R.ok(
                Optional.ofNullable(list)
                        .orElseThrow()
                        .stream()
                        .filter(item -> item.getZnonsap() == 0)
                        .toList()
        );
    }

    @ApiOperation(value = "根据单个公司代码查询数据")
    @GetMapping("/info/{bukrs}")
    public R<MdmSapBukrs> getByBukrs(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                     @NotBlank(message = "公司代码不能为空")
                                     @PathVariable(value = "bukrs") String bukrs) {
        List<MdmSapBukrs> list = bukrsService.listAll();
        return R.ok(
                Optional.ofNullable(list)
                        .orElseThrow()
                        .stream()
                        .filter(item -> bukrs.equals(item.getBukrs()))
                        .toList()
                        .getFirst()
        );
    }

    @ApiOperation(value = "获取所有的营销公司的公司代码数据")
    @GetMapping("/list/marketing")
    public R<List<MdmSapBukrs>> getMarketingCompanies() {
        List<MdmSapBukrs> list = bukrsService.listAll();
        return R.ok(
                Optional.ofNullable(list)
                        .orElseThrow()
                        .stream()
                        .filter(item -> item.getGstype() == 1)
                        .toList()
        );
    }

    @ApiOperation(value = "模糊搜索公司代码", notes = "根据公司代码或公司名称模糊搜索")
    @GetMapping("/search/{keyword}")
    public R<List<MdmSapBukrs>> searchCompanies(@PathVariable String keyword) {
        List<MdmSapBukrs> allData = bukrsService.listAll();
        String lowerKeyword = keyword.toLowerCase();
        List<MdmSapBukrs> result = allData.stream()
                .filter(item ->
                        (item.getBukrs() != null && item.getBukrs().toLowerCase().contains(lowerKeyword)) ||
                                (item.getName1() != null && item.getName1().toLowerCase().contains(lowerKeyword))
                )
                .toList();
        return R.ok(result);
    }
}
