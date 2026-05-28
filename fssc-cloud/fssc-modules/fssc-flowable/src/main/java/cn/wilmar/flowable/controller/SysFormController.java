package cn.wilmar.flowable.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.domain.FormOaField;
import cn.wilmar.flowable.domain.SysForm;
import cn.wilmar.flowable.domain.dto.MasterData;
import cn.wilmar.flowable.service.IFormOaFieldService;
import cn.wilmar.flowable.service.ISysFormService;
import cn.wilmar.flowable.util.CacheHelper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 表单Controller
 *
 * @author Tony
 * @date 2021-04-03
 */
@Api(tags = "表单管理")
@RestController
@RequestMapping("/form")
public class SysFormController extends BaseController {

    private final ISysFormService sysFormService;

    private final IFormOaFieldService formOaFieldService;

    private final RedisService redisService;

    @Autowired
    public SysFormController(ISysFormService sysFormService, IFormOaFieldService formOaFieldService, RedisService redisService) {
        this.sysFormService = sysFormService;
        this.formOaFieldService = formOaFieldService;
        this.redisService = redisService;
    }

    /**
     * 查询流程表单列表
     */
    @ApiOperation(value = "分页查询流程表单", response = SysForm.class)
    @RequiresPermissions("flowable:form:list")
    @GetMapping("/list")
    public TableDataInfo<SysForm> list(SysForm sysForm) {
        startPage();
        List<SysForm> list = sysFormService.selectSysFormList(sysForm);
        return getDataTable(list);
    }

    @ApiOperation(value = "查询流程表单", response = SysForm.class)
    @GetMapping("/formList")
    public R<List<SysForm>> formList(SysForm sysForm) {
        return R.ok(sysFormService.selectSysFormList(sysForm));
    }

    /**
     * 导出流程表单列表
     */
    @RequiresPermissions("flowable:form:export")
    @Log(title = "流程表单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysForm sysForm) {
        List<SysForm> list = sysFormService.selectSysFormList(sysForm);
        ExcelUtil<SysForm> util = new ExcelUtil<>(SysForm.class);
        util.exportExcel(response, list, "表单数据");
    }

    /**
     * 获取流程表单详细信息
     */
    @GetMapping(value = "/{formId}")
    public R<SysForm> getInfo(@PathVariable("formId") Integer formId) {
        return R.ok(sysFormService.selectSysFormById(formId));
    }

    @ApiOperation(value = "查询单据ID", response = SysForm.class)
    @GetMapping("/getFormId")
    public R<Integer> getFormId(@RequestParam(value = "formCode") String formCode,
                                @RequestParam(value = "businessType", required = false) String businessType) {
        return R.ok(sysFormService.getFormId(formCode, businessType));
    }

    /**
     * 新增流程表单
     */
    //@RequiresPermissions("flowable:form:add")
    @Log(title = "流程表单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysForm sysForm) {
        return toAjax(sysFormService.insertSysForm(sysForm));
    }

    /**
     * 修改流程表单
     */
    @Log(title = "流程表单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysForm sysForm) {
        return toAjax(sysFormService.updateSysForm(sysForm));
    }

    /**
     * 删除流程表单
     */
    @Log(title = "流程表单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{formIds}")
    public AjaxResult remove(@PathVariable Integer[] formIds) {
        return toAjax(sysFormService.deleteSysFormByIds(formIds));
    }

    /**
     * 查询流程类型
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>> 返回lable-value格式
     * @author: zhanliangliang
     * @time: 2024/6/26 17:15
     */
    @ApiOperation(value = "查询所有的流程类型")
    @GetMapping("/form-code/list")
    public R<List<MasterData>> listAllFormCode() {
        return R.ok(sysFormService.listAllFormCode());
    }

    /**
     * 根据流程类型查询业务类型
     *
     * @param formCodes 流程类型
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author: zhanliangliang
     * @time: 2024/6/27 9:44
     */
    @ApiOperation(value = "根据流程类型查询业务类型")
    @GetMapping("/buss-type/{formCodes}")
    public R<List<MasterData>> listBussTypeByFormCode(@ApiParam(value = "流程类型")
                                                      @PathVariable(value = "formCodes") String[] formCodes) {
        return R.ok(sysFormService.listBussTypeByFormCode(formCodes));
    }

    /**
     * 查询所有的业务类型
     *
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author: zhanliangliang
     * @time: 2024/7/5 16:39
     */
    @ApiOperation(value = "查询所有业务类型")
    @GetMapping("/buss-type/list")
    public R<List<MasterData>> listAllBussType() {
        return R.ok(sysFormService.listAllBussType());
    }

    /**
     * 根据业务类型ID获取业务类型描述 仅内部调用
     *
     * @param businessType 业务类型ID
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     * @author: zhanliangliang
     * @time: 2024/7/10 11:16
     */
    @InnerAuth
    @ApiOperation(value = "查询指定业务类型的描述")
    @GetMapping("/bussTypeDesc/{businessType}")
    public R<String> getBussTypeDesc(@PathVariable(value = "businessType")
                                     String businessType) {
        Map<String, String> bussTypeMap = sysFormService.listAllBussType()
                .stream()
                .filter(Objects::nonNull)
                .filter(m -> m.getValue() != null)
                .collect(Collectors.toMap(
                        MasterData::getValue,
                        m -> m.getLabel() == null ? "" : m.getLabel(),
                        (v1, v2) -> v1
                ));
        return R.ok(bussTypeMap.get(businessType));
    }

    @InnerAuth
    @ApiOperation(value = "查询指定流程类型的描述")
    @GetMapping("/procTypeDesc/{procType}")
    public R<String> getProcTypeDesc(@PathVariable(value = "procType")
                                     String procType) {
        Map<String, String> procTypeMap = sysFormService.listAllFormCode()
                .stream()
                .collect(Collectors.toMap(MasterData::getValue, MasterData::getLabel));

        return R.ok(procTypeMap.get(procType));
    }

    @InnerAuth
    @ApiOperation(value = "根据单据id获取oa字段配置信息")
    @GetMapping("/extract/{formId}/oa/fields")
    public R<List<FlowCfgOAFieldsVo>> extractOaField(@PathVariable("formId") Integer formId) {
        List<FormOaField> oaFieldList = formOaFieldService.getOaFieldByFormId(formId);
        if(CollUtil.isEmpty(oaFieldList)){
            return R.ok();
        }

        List<FlowCfgOAFieldsVo> oaFieldVoList = new ArrayList<>();
        oaFieldList.forEach(oaField -> {
            FlowCfgOAFieldsVo oaFieldsVo = new FlowCfgOAFieldsVo();
            oaFieldsVo.setFormId(formId);
            oaFieldsVo.setFiledId(oaField.getFiledId());
            oaFieldsVo.setTableRef(oaField.getFieldValueRef());
            oaFieldsVo.setColumnRef(oaField.getFieldAlias());
            oaFieldVoList.add(oaFieldsVo);
        });

        return R.ok(oaFieldVoList);
    }

    /**
     * 查询所有单据分类
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "查询所有单据分类")
    @GetMapping("/category/list")
    public R<List<MasterData>> listAllFormCategory() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, FlowConstant.FORM_CATEGORY));
    }

    /**
     * 查询单据优先级
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "查询单据优先级")
    @GetMapping("/priority/list")
    public R<List<MasterData>> listAllFormPriority() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, FlowConstant.FORM_PRIORITY));
    }

    /**
     * 查询流程状态
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "查询流程状态")
    @GetMapping("/flow_status/list")
    public R<List<MasterData>> listAllFlowStatus() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, FlowConstant.FLOW_STATUS));
    }

    @ApiOperation(value = "根据formId查询配置的提交前检查接口清单")
    @GetMapping("/checkUrlDict/{formId}")
    public R<List<MasterData>> getCheckUrlDict(@PathVariable("formId") int formId) {
        // 根据formId 查询流程类型，根据流程类型查询对应的字典码配置信息
        return R.ok(CacheHelper.getMasterDataByDic(redisService, sysFormService.getCheckUrlDict(formId)));
    }

}
