package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.CfgRppiRelation;
import cn.wilmar.acrc.service.ICfgRppiRelationService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

@Api(tags = "强制关联价策配置管理")
@RestController
@RequestMapping("/cfg/rppi")
public class CfgRppiRelationController extends BaseController {

    private final ICfgRppiRelationService cfgRppiRelationService;

    public CfgRppiRelationController(ICfgRppiRelationService cfgRppiRelationService) {
        this.cfgRppiRelationService = cfgRppiRelationService;
    }

    /**
     * 分页查询强制关联价策配置列表（按销售组织和事业部筛选）
     *
     * @param vkorg 销售组织
     * @param bu    事业部
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询强制关联价策配置", notes = "支持销售组织和事业部筛选", httpMethod = "GET")
    @RequiresPermissions("acrc:rppirelation:query")
    @GetMapping("/page")
    public TableDataInfo<CfgRppiRelation> selectPageList(
            @ApiParam(value = "销售组织") @RequestParam(required = false) String vkorg,
            @ApiParam(value = "事业部") @RequestParam(required = false) String bu) {
        startPage();
        return getDataTable(cfgRppiRelationService.selectPageList(vkorg, bu));
    }

    /**
     * 新增强制关联价策配置
     *
     * @param cfgRppiRelation 配置信息
     * @return 结果
     */
    @ApiOperation(value = "新增强制关联价策配置", notes = "新增一条配置记录", httpMethod = "POST")
    @RequiresPermissions("acrc:rppirelation:create")
    @PostMapping("/create")
    public R<Boolean> add(@RequestBody CfgRppiRelation cfgRppiRelation) {
        return R.ok(cfgRppiRelationService.insertCfgRppiRelation(cfgRppiRelation));
    }

    /**
     * 修改强制关联价策配置
     *
     * @param cfgRppiRelation 配置信息
     * @return 结果
     */
    @Log(title = "修改强制关联价策配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "修改强制关联价策配置", notes = "更新一条配置记录", httpMethod = "PUT")
    @RequiresPermissions("acrc:rppirelation:update")
    @PutMapping("/update")
    public R<Boolean> edit(@RequestBody CfgRppiRelation cfgRppiRelation) {
        return R.ok(cfgRppiRelationService.updateCfgRppiRelation(cfgRppiRelation));
    }

    /**
     * 删除强制关联价策配置
     *
     * @param id 配置ID
     * @return 结果
     */
    @Log(title = "删除强制关联价策配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除强制关联价策配置", notes = "根据ID删除一条配置记录", httpMethod = "DELETE")
    @RequiresPermissions("acrc:rppirelation:delete")
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(cfgRppiRelationService.deleteCfgRppiRelationById(id));
    }
}