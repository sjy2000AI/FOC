package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.CfgSpreadBearDiffreason;
import cn.wilmar.acrc.service.ICfgSpreadBearDiffreasonService;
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

@Api(tags = "差异承担方差异原因配置管理")
@RestController
@RequestMapping("/cfg/bearDiffreason")
public class CfgSpreadBearDiffreasonController extends BaseController {

    private final ICfgSpreadBearDiffreasonService cfgSpreadBearDiffreasonService;

    public CfgSpreadBearDiffreasonController(ICfgSpreadBearDiffreasonService cfgSpreadBearDiffreasonService) {
        this.cfgSpreadBearDiffreasonService = cfgSpreadBearDiffreasonService;
    }

    /**
     * 分页查询差异原因配置列表（按差异承担方筛选）
     *
     * @param bear 差异承担方
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询差异原因配置", notes = "支持差异承担方筛选", httpMethod = "GET")
    @RequiresPermissions("acrc:bearDiffreason:query")
    @GetMapping("/page")
    public TableDataInfo<CfgSpreadBearDiffreason> selectPageList(
            @ApiParam(value = "差异承担方") @RequestParam(required = false) String bear) {
        startPage();
        return getDataTable(cfgSpreadBearDiffreasonService.selectPageList(bear));
    }

    /**
     * 新增差异原因配置
     *
     * @param cfgSpreadBearDiffreason 配置信息
     * @return 结果
     */
    @ApiOperation(value = "新增差异原因配置", notes = "新增一条配置记录", httpMethod = "POST")
    @RequiresPermissions("acrc:bearDiffreason:create")
    @PostMapping("/create")
    public R<Boolean> add(@RequestBody CfgSpreadBearDiffreason cfgSpreadBearDiffreason) {
        return R.ok(cfgSpreadBearDiffreasonService.insertCfgSpreadBearDiffreason(cfgSpreadBearDiffreason));
    }

    /**
     * 修改差异原因配置
     *
     * @param cfgSpreadBearDiffreason 配置信息
     * @return 结果
     */
    @Log(title = "修改差异原因配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "修改差异原因配置", notes = "更新一条配置记录", httpMethod = "PUT")
    @RequiresPermissions("acrc:bearDiffreason:update")
    @PutMapping("/update")
    public R<Boolean> edit(@RequestBody CfgSpreadBearDiffreason cfgSpreadBearDiffreason) {
        return R.ok(cfgSpreadBearDiffreasonService.updateCfgSpreadBearDiffreason(cfgSpreadBearDiffreason));
    }

    /**
     * 删除差异原因配置
     *
     * @param id 配置ID
     * @return 结果
     */
    @Log(title = "删除差异原因配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除差异原因配置", notes = "根据ID删除一条配置记录", httpMethod = "DELETE")
    @RequiresPermissions("acrc:bearDiffreason:delete")
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(cfgSpreadBearDiffreasonService.deleteCfgSpreadBearDiffreasonById(id));
    }
}