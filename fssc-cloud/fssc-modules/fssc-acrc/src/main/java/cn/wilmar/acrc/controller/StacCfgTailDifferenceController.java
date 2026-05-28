package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.StacCfgTailDifference;
import cn.wilmar.acrc.service.IStacCfgTailDifferenceService;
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

@Api(tags = "赊销客户尾差金额配置管理")
@RestController
@RequestMapping("/stac/tailDifference")
public class StacCfgTailDifferenceController extends BaseController {

    private final IStacCfgTailDifferenceService stacCfgTailDifferenceService;

    public StacCfgTailDifferenceController(IStacCfgTailDifferenceService stacCfgTailDifferenceService) {
        this.stacCfgTailDifferenceService = stacCfgTailDifferenceService;
    }

    @ApiOperation(value = "分页查询尾差金额配置", notes = "支持事业部筛选", httpMethod = "GET")
    @RequiresPermissions("acrc:tailDifference:query")
    @GetMapping("/page")
    public TableDataInfo<StacCfgTailDifference> selectPageList(
            @ApiParam(value = "事业部") @RequestParam(required = false) String bu) {
        startPage();
        return getDataTable(stacCfgTailDifferenceService.selectPageList(bu));
    }

    @ApiOperation(value = "新增尾差金额配置", notes = "新增一条配置记录", httpMethod = "POST")
    @RequiresPermissions("acrc:tailDifference:create")
    @PostMapping("/create")
    public R<Boolean> add(@RequestBody StacCfgTailDifference stacCfgTailDifference) {
        return R.ok(stacCfgTailDifferenceService.insertStacCfgTailDifference(stacCfgTailDifference));
    }

    @Log(title = "修改尾差金额配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "修改尾差金额配置", notes = "更新一条配置记录", httpMethod = "PUT")
    @RequiresPermissions("acrc:tailDifference:update")
    @PutMapping("/update")
    public R<Boolean> edit(@RequestBody StacCfgTailDifference stacCfgTailDifference) {
        return R.ok(stacCfgTailDifferenceService.updateStacCfgTailDifference(stacCfgTailDifference));
    }

    @Log(title = "删除尾差金额配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除尾差金额配置", notes = "根据ID删除一条配置记录", httpMethod = "DELETE")
    @RequiresPermissions("acrc:tailDifference:delete")
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(stacCfgTailDifferenceService.deleteStacCfgTailDifferenceById(id));
    }
}