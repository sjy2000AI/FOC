package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.service.ICfgStacRepayDetailFieldsService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 回款明细结构化数据配置表
 *
 * @author zhouming
 * @date 2024年11月6日 17:49
 */
@Api(tags = "回款明细结构化数据配置表接口类")
@RestController
@RequestMapping("/cfg-stac-repay-fields")
@Deprecated
public class CfgStacRepayDetailFieldsController extends BaseController {

    private final ICfgStacRepayDetailFieldsService stacRepayFieldsService;

    private final RedisService redisService;

    @Autowired
    public CfgStacRepayDetailFieldsController(ICfgStacRepayDetailFieldsService stacRepayFieldsService, RedisService redisService) {
        this.stacRepayFieldsService = stacRepayFieldsService;
        this.redisService = redisService;
    }

    /**
     * 获取回款明细结构化数据字段配置列表
     */
    @ApiOperation(value = "获取回款明细结构化数据字段配置列表")
    @RequiresPermissions("acrc:stacRepayFields:list")
    @GetMapping("/list")
    public TableDataInfo list() {
        startPage();
        return getDataTable(stacRepayFieldsService.list());
    }

    /**
     * 新增、编辑回款明细结构化数据字段配置
     */
    @ApiOperation(value = "新增回款明细结构化数据字段配置")
    @RequiresPermissions("acrc:stacRepayFields:edit")
    @Log(title = "回款明细结构化数据字段配置", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Boolean> saveOrUpdate(@Validated @RequestBody ValidateList<CfgStacRepayDetailFields> addRepayFieldsList) {
        return R.ok(stacRepayFieldsService.saveRepayDetailFields(addRepayFieldsList));
    }

    /**
     * 删除回款明细结构化数据字段配置
     */
    @ApiOperation(value = "删除回款明细结构化数据字段配置")
    //@RequiresPermissions("acrc:stacRepayFields:remove")
    @Log(title = "回款明细结构化数据字段配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> remove(@PathVariable Long[] ids) {
        return R.ok(stacRepayFieldsService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 查询自动清账数据状态
     *
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "回款明细结构化数据字段配置字段信息")
    @GetMapping("/info")
    @RequiresPermissions("acrc:stacRepayFields:list")
    public R<List<MasterData>> info() {
        return R.ok(DictUtil.getMasterDataByDic(redisService, StacConstant.AUTO_STAC_EMAIL_FIELDS));
    }

}
