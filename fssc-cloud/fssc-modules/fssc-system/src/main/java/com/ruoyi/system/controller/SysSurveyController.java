package com.ruoyi.system.controller;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.domain.SysSurvey;
import com.ruoyi.system.service.ISysSurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 问卷调查配置操作处理
 * @author zhouming
 * @date 2024年11月6日 17:49
 */
@RestController
@RequestMapping("/survey")
public class SysSurveyController extends BaseController {

    private final ISysSurveyService surveyService;

    @Autowired
    public SysSurveyController(ISysSurveyService surveyService) {
        this.surveyService = surveyService;
    }

    /**
     * 获取问卷调查配置列表
     */
    @RequiresPermissions("system:survey:list")
    @GetMapping("/list")
    public TableDataInfo list(SysSurvey survey)
    {
        startPage();
        List<SysSurvey> list = surveyService.selectSurveyList(survey);
        return getDataTable(list);
    }

    /**
     * 根据问卷调查配置编号获取详细信息
     */
    @RequiresPermissions("system:survey:query")
    @GetMapping(value = "/{surveyId}")
    public R<SysSurvey> getInfo(@PathVariable Long surveyId)
    {
        return R.ok(surveyService.getById(surveyId));
    }

    /**
     * 新增问卷调查配置
     */
    @RequiresPermissions("system:survey:add")
    @Log(title = "问卷调查配置", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Boolean> add(@Validated @RequestBody SysSurvey survey){
        //先将之前更新为历史状态
        SysSurvey sysSurveyHis = surveyService.selectSurvey();
        if(sysSurveyHis != null){
            sysSurveyHis.setStatus(CommonConstants.NO_FLAG);
            surveyService.updateById(sysSurveyHis);
        }

        return R.ok(surveyService.saveOrUpdate(survey));
    }

    /**
     * 修改问卷调查配置
     */
    @RequiresPermissions("system:survey:edit")
    @Log(title = "问卷调查配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Boolean> edit(@Validated @RequestBody SysSurvey survey)
    {
        //先将之前更新为历史状态
        SysSurvey sysSurveyHis = surveyService.selectSurvey();
        if(sysSurveyHis != null){
            sysSurveyHis.setStatus(CommonConstants.NO_FLAG);
            surveyService.updateById(sysSurveyHis);
        }

        return R.ok(surveyService.saveOrUpdate(survey));
    }

    /**
     * 删除问卷调查配置
     */
    @RequiresPermissions("system:survey:remove")
    @Log(title = "问卷调查配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{surveyIds}")
    public R<Boolean> remove(@PathVariable Long[] surveyIds)
    {
        return R.ok(surveyService.removeByIds(Arrays.asList(surveyIds)));
    }

    /**
     * 获取有效的问卷调查配置
     */
    @GetMapping(value = "/effective")
    public R<SysSurvey> getEffectiveSurvey()
    {
        return R.ok(surveyService.getEffectiveSurvey());
    }

}
