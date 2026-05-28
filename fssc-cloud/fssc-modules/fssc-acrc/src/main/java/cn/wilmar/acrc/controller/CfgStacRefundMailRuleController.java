package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.dto.CfgStacRefundMailRuleDto;
import cn.wilmar.acrc.domain.dto.MailFolderInfo;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import cn.wilmar.acrc.enums.MicrosoftMailEnum;
import cn.wilmar.acrc.service.ICfgStacRefundMailRuleService;
import cn.wilmar.acrc.service.ICfgStacRepayDetailFieldsService;
import cn.wilmar.acrc.service.IStacEmailPayDetailService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Comparator;
import java.util.List;

import static com.ruoyi.common.core.domain.R.fail;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 清账流程邮件抓取配置接口
 * @date 2025/3/6 8:54
 */
@Api(tags = "清账流程邮件抓取配置接口")
@RestController
@RequestMapping(value = "/stac-refund-mail-rule")
public class CfgStacRefundMailRuleController extends BaseController {

    private final ICfgStacRefundMailRuleService stacRefundMailRuleService;

    private final IStacEmailPayDetailService stacEmailPayDetailService;

    private final ICfgStacRepayDetailFieldsService cfgStacRepayDetailFieldsService;

    @Autowired
    public CfgStacRefundMailRuleController(ICfgStacRefundMailRuleService stacRefundMailRuleService, IStacEmailPayDetailService stacEmailPayDetailService, ICfgStacRepayDetailFieldsService cfgStacRepayDetailFieldsService) {
        this.stacRefundMailRuleService = stacRefundMailRuleService;
        this.stacEmailPayDetailService = stacEmailPayDetailService;
        this.cfgStacRepayDetailFieldsService = cfgStacRepayDetailFieldsService;
    }

    @ApiOperation(value = "获取回款明细结构化数据字段配置列表")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    @PostMapping("/list")
    public TableDataInfo<CfgStacRefundMailRuleDto> list(@RequestBody CfgStacRefundMailRuleVO cfgStacRefundMailRuleVO) {
        startPage();
        return getDataTable(stacRefundMailRuleService.getRuleList(cfgStacRefundMailRuleVO));
    }

    @ApiOperation(value = "导出回款明细结构化数据字段配置列表")
    @RequiresPermissions("acrc:stacRefund:mailRule:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody CfgStacRefundMailRuleVO cfgStacRefundMailRuleVO) {
        List<CfgStacRefundMailRuleDto> data = stacRefundMailRuleService.getRuleList(cfgStacRefundMailRuleVO);
        ExcelUtil<CfgStacRefundMailRuleDto> excelUtil = new ExcelUtil<>(CfgStacRefundMailRuleDto.class);
        excelUtil.exportExcel(response, data, "回款明细邮件抓取规则配置表");
    }

    @ApiOperation(value = "保存或者更新回款明细结构化数据字段配置")
    @RequiresPermissions("acrc:stacRefund:mailRule:update")
    @PostMapping("/saveOrUpdate")
    @Log(title = "保存或者更新回款明细结构化数据字段配置", businessType = BusinessType.INSERT)
    public R<Void> saveOrUpdate(@Validated @RequestBody CfgStacRefundMailRule cfgStacRefundMailRule) {
        if (stacRefundMailRuleService.saveOrUpdateMailRule(cfgStacRefundMailRule)) {
            return R.ok();
        }
        return fail("数据更新失败！");
    }

    /**
     * 根据ID逻辑删除邮件抓取规则配置
     *
     * @param ids id数组
     * @return: com.ruoyi.common.core.domain.R<java.lang.Void>
     * @author: zhanliangliang
     * @time: 2025/3/19 15:22
     */
    @ApiOperation(value = "根据ID逻辑删除邮件抓取规则配置")
    @RequiresPermissions("acrc:stacRefund:mailRule:delete")
    @PutMapping("/delete/rule/{ids}")
    @Log(title = "根据ID逻辑删除邮件抓取规则配置", businessType = BusinessType.DELETE)
    public R<Void> deleteRule(@ApiParam(value = "id数组") @PathVariable("ids") Long[] ids) {
        if (stacRefundMailRuleService.deleteByIds(ids)) {
            return R.ok();
        }
        return R.fail("删除失败！");
    }

    /**
     * 根据ID逻辑删除邮件抓取字段配置
     *
     * @param ids id数组
     * @return: com.ruoyi.common.core.domain.R<java.lang.Void>
     * @author: zhanliangliang
     * @time: 2025/3/19 15:23
     */
    @ApiOperation(value = "根据ID逻辑删除邮件抓取字段配置")
    @RequiresPermissions("acrc:stacRefund:mailRule:delete")
    @PutMapping("/delete/field/{ids}")
    @Log(title = "根据ID逻辑删除邮件抓取字段配置", businessType = BusinessType.DELETE)
    public R<Void> deleteField(@ApiParam(value = "id数组") @PathVariable("ids") Long[] ids) {
        if (cfgStacRepayDetailFieldsService.deleteByIds(ids)) {
            return R.ok();
        }
        return R.fail("删除失败！");
    }

    /**
     * @description: 获取邮件附件抓取类型下拉框
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/3/6 9:00
     */
    @ApiOperation(value = "获取邮件附件抓取类型下拉框")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    @GetMapping("/fetch-type/attachment")
    public R<List<MasterData>> getAttachFetchTypeList() {
        return R.ok(stacRefundMailRuleService.getFetchTypeList(MicrosoftMailEnum.AREA_ATTACHMENT.getAreaId()));
    }

    @ApiOperation(value = "获取正文抓取类型下拉框")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    @GetMapping("/fetch-type/body")
    public R<List<MasterData>> getBodyFetchTypeList() {
        return R.ok(stacRefundMailRuleService.getFetchTypeList(MicrosoftMailEnum.AREA_BODY.getAreaId()));
    }

    /**
     * 获取邮件抓取文件夹下拉框
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/3/6 9:13
     */
    @ApiOperation(value = "获取邮件抓取文件夹下拉框")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    @GetMapping("/mail-folder")
    public R<List<MailFolderInfo>> getMailFolderList() {
        return R.ok(stacEmailPayDetailService.getMailFolderList());
    }

    /**
     * 获取邮件抓取区域下拉框
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/3/6 9:13
     */
    @ApiOperation(value = "获取邮件抓取区域下拉框")
    @GetMapping("/mail-fetch-area")
    public R<List<MasterData>> getMailFetchAreaList() {
        return R.ok(stacRefundMailRuleService.getMailFetchAreaList());
    }

    /**
     * 获取AI大模型提示词下拉框
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/3/11 15:33
     */
    @ApiOperation(value = "获取AI大模型提示词下拉框")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    @GetMapping("/ai-prompt")
    public R<List<MasterData>> getAiPromptList() {
        return R.ok(stacRefundMailRuleService.getAiPromptList());
    }

    /**
     * 查询自动清账数据状态
     *
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "回款明细结构化数据字段配置字段信息")
    @GetMapping("/email-fields")
    @RequiresPermissions("acrc:stacRefund:mailRule:list")
    public R<List<MasterData>> info() {
        List<SysDictData> dicList = DictUtils.getDictCache(StacConstant.AUTO_STAC_EMAIL_FIELDS);
        // 使用Stream API进行排序和转换
        return R.ok(dicList.stream()
                .sorted(Comparator.comparingLong(SysDictData::getDictSort))
                .map(sysDict -> new MasterData(sysDict.getDictValue(), sysDict.getDictLabel()))
                .toList());
    }
}
