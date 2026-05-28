package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.WithheldAmountDirConfig;
import cn.wilmar.acrc.service.IWithheldAmountDirConfigService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 暂扣款目录配置 Controller
 *
 * @author yourname
 * @date 2023-xx-xx
 */
@RestController
@RequestMapping("/withheldAmountDirConfig")
@Api(tags = "暂扣款目录配置")
public class WithheldAmountDirConfigController extends BaseController {
    /**
     * 暂扣款目录配置 Service
     */
    private final IWithheldAmountDirConfigService withheldAmountDirConfigService;

    @Autowired
    public WithheldAmountDirConfigController(IWithheldAmountDirConfigService withheldAmountDirConfigService) {
        this.withheldAmountDirConfigService = withheldAmountDirConfigService;
    }

    /**
     * 查询暂扣款目录配置
     */
    @ApiOperation(value = "查询暂扣款目录配置", httpMethod = "GET")
    @GetMapping("/list")
    public TableDataInfo list(WithheldAmountDirConfig withheldAmountDirConfig) {
        return getDataTable(withheldAmountDirConfigService.listWithheldAmountDirConfig(withheldAmountDirConfig));
    }

    /**
     * 保存暂扣款目录配置
     */
    @ApiOperation(value = "保存暂扣款目录配置", httpMethod = "POST")
    @PostMapping
    public R<Boolean> add(@RequestBody WithheldAmountDirConfig withheldAmountDirConfig) {
        return R.ok(withheldAmountDirConfigService.saveOrUpdateWithheldAmountDirConfig(withheldAmountDirConfig));
    }

    /**
     * 删除暂扣款目录配置
     */
    @ApiOperation("批量删除暂扣款目录配置")
    @Log(title = "批量删除暂扣款目录配置", businessType = BusinessType.DELETE)
    @DeleteMapping
    public R<Boolean> add(@RequestParam("ids") List<Long> ids) {
        Boolean result = withheldAmountDirConfigService.lambdaUpdate()
                .in(WithheldAmountDirConfig::getId, ids)
                .remove();
        return R.ok(result);
    }

    /**
     * 导出
     */
    @ApiOperation("导出列表")
    @Log(title = "暂扣款目录配置导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WithheldAmountDirConfig withheldAmountDirConfig) {
        List<WithheldAmountDirConfig> list = withheldAmountDirConfigService.listWithheldAmountDirConfig(withheldAmountDirConfig);
        ExcelUtil<WithheldAmountDirConfig> util = new ExcelUtil<>(WithheldAmountDirConfig.class);
        util.exportExcel(response, list, "暂扣款目录配置数据");
    }

    /**
     * 是否存在配置
     * <p>集团、系统编码、客户编码三个维度任一有匹配配置即返回 true</p>
     */
    @ApiOperation(value = "是否存在配置", httpMethod = "GET")
    @GetMapping("/exists")
    public R<Boolean> exists(
            @ApiParam(name = "grp", value = "集团")
            @RequestParam(value = "grp", required = false) String grp,
            @ApiParam(name = "systemCode", value = "系统编码")
            @RequestParam(value = "systemCode", required = false) String systemCode,
            @ApiParam(name = "customerCode", value = "客户编码")
            @RequestParam(value = "customerCode", required = false) String customerCode) {
        return R.ok(withheldAmountDirConfigService.existsConfig(grp, systemCode, customerCode));
    }
}
