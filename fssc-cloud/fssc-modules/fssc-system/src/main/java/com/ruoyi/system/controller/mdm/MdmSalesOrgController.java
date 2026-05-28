package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSalesOrgnization;
import com.ruoyi.system.service.IMdmSalesOrgnizationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.controller
 * @className: MdmSalesOrgController
 * @description: 接收销售组织主数据
 * @author: guofeng5
 * @createAt: 2024-01-24 21:47
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-24 21:47
 * @comments: 接收销售组织主数据
 * @version: V1.0
 */
@Api(tags = "销售组织主数据")
@Slf4j
@RestController
@RequestMapping("/mdmVkorg")
public class MdmSalesOrgController {

    @Autowired
    IMdmSalesOrgnizationService vkorgService;

    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/list/all")
    public R<List<MdmSalesOrgnization>> listAll(){
        return R.ok(vkorgService.listAll());
    }
    @ApiOperation(value = "缓存中获取所有销售组织主数据")
    @GetMapping("/list/{bukrs}")
    public R<List<MdmSalesOrgnization>> listByBukrs(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                          @NotBlank(message = "公司代码不能为空")
                                          @PathVariable(value = "bukrs") String bukrs){
        return R.ok(vkorgService.listByBukrs(bukrs));
    }
}