package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.CfgSpreadTail;
import cn.wilmar.acrc.service.ICfgSpreadTailService;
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

@Api(tags = "价差尾差配置管理")
@RestController
@RequestMapping("/cfg/spreadTail")
public class CfgSpreadTailController extends BaseController {

    private final ICfgSpreadTailService cfgSpreadTailService;

    public CfgSpreadTailController(ICfgSpreadTailService cfgSpreadTailService) {
        this.cfgSpreadTailService = cfgSpreadTailService;
    }

    @ApiOperation(value = "分页查询价差尾差配置", notes = "支持事业部筛选", httpMethod = "GET")
    @RequiresPermissions("acrc:spreadTail:query")
    @GetMapping("/page")
    public TableDataInfo<CfgSpreadTail> selectPageList(
            @ApiParam(value = "事业部") @RequestParam(required = false) String bu) {
        startPage();
        return getDataTable(cfgSpreadTailService.selectPageList(bu));
    }

    @ApiOperation(value = "新增价差尾差配置", notes = "新增一条配置记录", httpMethod = "POST")
    @RequiresPermissions("acrc:spreadTail:create")
    @PostMapping("/create")
    public R<Boolean> add(@RequestBody CfgSpreadTail cfgSpreadTail) {
        return R.ok(cfgSpreadTailService.insertCfgSpreadTail(cfgSpreadTail));
    }

    @Log(title = "修改价差尾差配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "修改价差尾差配置", notes = "更新一条配置记录", httpMethod = "PUT")
    @RequiresPermissions("acrc:spreadTail:update")
    @PutMapping("/update")
    public R<Boolean> edit(@RequestBody CfgSpreadTail cfgSpreadTail) {
        return R.ok(cfgSpreadTailService.updateCfgSpreadTail(cfgSpreadTail));
    }

    @Log(title = "删除价差尾差配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除价差尾差配置", notes = "根据ID删除一条配置记录", httpMethod = "DELETE")
    @RequiresPermissions("acrc:spreadTail:delete")
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(cfgSpreadTailService.deleteCfgSpreadTailById(id));
    }
}