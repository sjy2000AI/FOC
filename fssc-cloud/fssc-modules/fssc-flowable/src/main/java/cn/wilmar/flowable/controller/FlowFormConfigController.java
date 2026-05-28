package cn.wilmar.flowable.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.domain.*;
import cn.wilmar.flowable.domain.vo.FlowFormConfigVo;
import cn.wilmar.flowable.domain.vo.FormOaFieldVo;
import cn.wilmar.flowable.service.IFormFieldAttrService;
import cn.wilmar.flowable.service.IFormFieldPrivilegeService;
import cn.wilmar.flowable.service.IFormOaFieldService;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单属性和权限配置
 * @date 2024/5/29 13:48
 */
@Api(tags = "表单属性和权限配置")
@RestController
@RequestMapping("/flow-form-conf")
public class FlowFormConfigController extends BaseController {

    private final IFormFieldAttrService formFieldAttrService;
    private final IFormFieldPrivilegeService formFieldPrivilegeService;
    private final IFormOaFieldService formOaFieldService;

    @Autowired
    public FlowFormConfigController(IFormFieldAttrService formFieldAttrService, IFormFieldPrivilegeService formFieldPrivilegeService, IFormOaFieldService formOaFieldService) {
        this.formFieldAttrService = formFieldAttrService;
        this.formFieldPrivilegeService = formFieldPrivilegeService;
        this.formOaFieldService = formOaFieldService;
    }

    @ApiOperation(value = "查询表单属性配置")
    @PostMapping("/attr/info")
    public R<FormFieldAttr> getFormAttrConfig(@RequestBody @Validated FlowFormConfigVo flowFormConfigVo) {
        return R.ok(formFieldAttrService.getByCondition(flowFormConfigVo));
    }

    @Log(title = "保存表单属性配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "保存表单属性配置")
    @PostMapping("/attr/saveOrUpdate")
    @Transactional(rollbackFor = {Exception.class})
    public R<Void> saveOrUpdateFormAttr(@RequestBody FormFieldAttr formFieldAttr) {
        boolean saveFieldAttr = formFieldAttrService.saveOrUpdate(formFieldAttr);
        //同步字段到OA
        formOaFieldService.syncField2Oa(formFieldAttr.getFormId());
        if (saveFieldAttr) {
            return R.ok();
        }

        return R.fail("保存表单字段属性配置失败！");
    }

    @Log(title = "根据ID删除表单属性配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "根据ID删除表单属性配置")
    @DeleteMapping("/attr/{id}")
    public R<Void> deleteFormAttrById(@PathVariable("id") Long id) {
        if (formFieldAttrService.removeById(id)) {
            return R.ok();
        }
        return R.fail("删除表单字段属性配置失败！");
    }

    @ApiOperation(value = "查询表单权限配置")
    @PostMapping("/privilege/info")
    public R<List<FormFieldPrivilege>> getFormPrivilegeConfig(@RequestBody @Validated FlowFormConfigVo flowFormConfigVo) {
        return R.ok(formFieldPrivilegeService.getByCondition(flowFormConfigVo));
    }

    @Log(title = "保存表单字段权限配置", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "保存表单字段权限配置")
    @PostMapping("/privilege/saveOrUpdate")
    public R<Void> saveOrUpdateFormPrivilege(@RequestBody List<FormFieldPrivilege> formFieldPrivileges) {
        if (formFieldPrivilegeService.saveOrUpdateBatch(formFieldPrivileges)) {
            return R.ok();
        }

        return R.fail("保存表单字段权限配置失败！");
    }

    @Log(title = "根据一个或多个ID删除表单权限配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "根据一个或多个ID删除表单权限配置")
    @DeleteMapping("/privilege/{ids}")
    public R<Void> deleteFormPrivilegeById(@PathVariable("ids") Long[] ids) {
        if (formFieldPrivilegeService.removeByIds(Arrays.stream(ids).toList())) {
            return R.ok();
        }
        return R.fail("删除表单字段权限配置失败！");
    }

    @ApiOperation(value = "根据单据号、节点、流程状态获取任务节点信息")
    @PostMapping("/runtime/privilege/info")
    public R<FormFieldPrivilege> getFormPrivilegeInfo(@RequestBody @Validated FlowFormConfigVo flowFormConfigVo) {
        //草稿、填单状态
        String status = flowFormConfigVo.getStatus();
        //申请节点(申请人代办, 我的草稿, 我的申请)的操作直接取申请界面的字段配置
        /**
         * 1、前端代办nodeType=0时，获取字段权限配置时taskNodeId传值和草稿一样
         * 2、后端获取字段权限配置移除根据退回状态取配置
         * modify by zhouming 2024年9月25日 15:55
         */
        String taskNodeId = flowFormConfigVo.getTaskNodeId();
        if(ProcessConstants.Status.APPL.getState().equals(status)
                || FlowConstant.APPL_TASK_NODE.equals(taskNodeId)){
            flowFormConfigVo.setTaskNodeId(ProcessConstants.Status.APPL.getState());
        }

        List<FormFieldPrivilege> formPrivileges = formFieldPrivilegeService.getByCondition(flowFormConfigVo);
        if(CollUtil.isEmpty(formPrivileges)){
            return R.ok();
        }

        return R.ok(formPrivileges.getFirst());
    }

    @ApiOperation(value = "根据表单ID删除表OA字段配置")
    @DeleteMapping("/oa/field/{formId}")
    public R<String> deleteOaFieldByFormId(@PathVariable("formId") Integer formId) {
        if (formOaFieldService.deleteOaFieldByFormId(formId)) {
            return R.ok();
        }

        return R.fail("删除表单字段权限配置失败！");
    }

    @ApiOperation(value = "保存表单OA字段配置")
    @PostMapping("/oa/field")
    public R<Void> saveOrUpdateOaField(@RequestBody List<FormOaField> formOaFieldList) {
        //#920 保存表单OA字段配置时，需要先删除再保存
        if (CollUtil.isNotEmpty(formOaFieldList)) {
            if (formOaFieldService.coverData(formOaFieldList)) {
                return R.ok();
            }
        }

        return R.fail("保存表单OA字段配置失败！");
    }

    @ApiOperation(value = "查询表单OA字段配置", response = SysForm.class)
    @GetMapping("/oa/field/{formId}")
    public R<List<FormOaFieldVo>> formOaFieldList(@PathVariable("formId") Integer formId) {
        List<FormOaField> oaFields = formOaFieldService.getOaFieldByFormId(formId);
        List<FormOaFieldVo> fieldsVolist = new ArrayList<>();
        for (FormOaField fields : oaFields) {
            FormOaFieldVo oaFieldVo = new FormOaFieldVo();
            BeanUtils.copyProperties(fields, oaFieldVo);
            fieldsVolist.add(oaFieldVo);
        }

        return R.ok(fieldsVolist);
    }

}
