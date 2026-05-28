package com.ruoyi.system.controller.mdm;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.system.api.domain.MdmSapVkorg;
import com.ruoyi.system.service.IMdmSapVkorgService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 销售组织主数据Controller
 */
@Api(tags = "销售组织主数据管理")
@RestController
@RequestMapping("/sapVkorg")
public class MdmSapVkorgController extends BaseController {

    private final IMdmSapVkorgService vkorgService;

    @Autowired
    public MdmSapVkorgController(IMdmSapVkorgService vkorgService) {
        this.vkorgService = vkorgService;
    }

    @ApiOperation(value = "模糊搜索销售组织", notes = "根据销售组织代码或描述模糊搜索")
    @GetMapping("/search/{keyword}")
    public R<List<MdmSapVkorg>> searchVkorgs(
            @ApiParam(value = "搜索关键词", required = true)
            @PathVariable String keyword) {
        return R.ok(vkorgService.searchVkorgs(keyword));
    }
}