package cn.wilmar.acrc.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgDeductionTypeCauseRelation;
import cn.wilmar.acrc.domain.CfgDiscountTypeBear;
import cn.wilmar.acrc.domain.CfgDiscountTypeMode;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.CfgDiscountTypeModeDTO;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.service.ICfgDeductionTypeCauseRelationService;
import cn.wilmar.acrc.service.ICfgDiscountTypeBearService;
import cn.wilmar.acrc.service.ICfgDiscountTypeModeService;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 票折扣款类型和处理方式配置接口类
 * @Author: xinpu
 * @Date: 2024-11-10 16:15
 * @Version: v1.0
 **/
@RestController
@RequestMapping("/discountTypeConfig")
@Api(tags = "扣款类型和处理方式配置接口")
@Slf4j
public class DiscountTypeModeController extends BaseController {
    private final ICfgDiscountTypeBearService cfgDiscountTypeBearService;
    private final ICfgDiscountTypeModeService cfgDiscountTypeModeService;
    private final ICfgDeductionTypeCauseRelationService deductionTypeCauseRelationService;

    @Autowired
    public DiscountTypeModeController(ICfgDiscountTypeBearService cfgDiscountTypeBearService,
                                      ICfgDiscountTypeModeService cfgDiscountTypeModeService,
                                      ICfgDeductionTypeCauseRelationService deductionTypeCauseRelationService) {
        this.cfgDiscountTypeBearService = cfgDiscountTypeBearService;
        this.cfgDiscountTypeModeService = cfgDiscountTypeModeService;
        this.deductionTypeCauseRelationService = deductionTypeCauseRelationService;
    }

    @ApiOperation(value = "获取下拉框选项", notes = "加载下拉框选项", httpMethod = "GET")
    @GetMapping("/initData")
    public R<Map<String, Object>> pageInitData() {
        // 流程类型，扣款类型，差异承担方，订单原因，处理方式，金额类型
        return R.ok(cfgDiscountTypeModeService.getPageInitData());
    }

    @ApiOperation(value = "新增或修改扣款类型和差异承担方配置数据", httpMethod = "POST")
    @PostMapping("/bear")
    public R saveOrUpdateBearConfig(@ApiParam(name = "input", value = "新增扣款类型和差异承担方配置数据", required = true)
                                    @RequestBody @Validated @NotNull ValidateList<CfgDiscountTypeBear> input) {
        // 先判断是否存在，存在时报错，不允许新增
        String checkStr = cfgDiscountTypeBearService.isCfgKeyExisted(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        if (cfgDiscountTypeBearService.saveOrUpdateBatch(input)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }

    @ApiOperation(value = "根据主键ID删除扣款类型和差异承担方配置数据", httpMethod = "DELETE")
    @DeleteMapping("/bear/{ids}")
    public R delBearConfig(@ApiParam(name = "ids", value = "配置id", required = true)
                           @PathVariable Long[] ids) {
        if (cfgDiscountTypeBearService.removeByIds(Arrays.stream(ids).toList())) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
    }

    @ApiOperation(value = "查询扣款类型和差异承担方配置数据", httpMethod = "GET")
    @GetMapping("/bear/list")
    public R<List<CfgDiscountTypeBear>> searchBearConfig() {
        List<CfgDiscountTypeBear> list = cfgDiscountTypeBearService.list(null);
        TicketDiscountUtils.converDeductionBearDesc(list);
        return R.ok(list);
    }

    @ApiOperation(value = "导出扣款类型和差异承担方配置数据", httpMethod = "POST")
    @PostMapping("/bear/excel")
    public void exportBearConfig(HttpServletResponse response) {
        ExcelUtil<CfgDiscountTypeBear> util = new ExcelUtil<>(CfgDiscountTypeBear.class);
        List<CfgDiscountTypeBear> data = cfgDiscountTypeBearService.list(null);
        //处理描述字段
        TicketDiscountUtils.converDeductionBearDesc(data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }


    @ApiOperation(value = "新增或修改扣款类型&处理方式&订单原因配置", httpMethod = "POST")
    @PostMapping("/mode")
    public R saveOrUpdateModeCfg(@ApiParam(name = "input", value = "扣款类型和处理方式配置数据", required = true)
                                 @RequestBody @Validated @NotNull ValidateList<CfgDiscountTypeMode> input) {
        // 先判断是否存在，存在时报错，不允许新增
        String checkStr = cfgDiscountTypeModeService.checkData(input, false);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        if (cfgDiscountTypeModeService.saveOrUpdateBatch(input)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }

    @ApiOperation(value = "根据主键ID删除扣款类型&处理方式&订单原因配置", httpMethod = "DELETE")
    @DeleteMapping("/mode/{ids}")
    public R deleteModeCfg(@ApiParam(name = "id", value = "主键ID", required = true)
                           @PathVariable Long[] ids) {
        if (cfgDiscountTypeModeService.removeByIds(Arrays.stream(ids).toList())) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
    }

    @ApiOperation(value = "查询扣款类型&处理方式&订单原因配置", httpMethod = "GET")
    @GetMapping("/mode/list")
    public R<List<CfgDiscountTypeMode>> getModeCfgData() {
        List<CfgDiscountTypeMode> list = cfgDiscountTypeModeService.list(null);
        TicketDiscountUtils.converDeductionModeCfgDesc(list);
        return R.ok(list);
    }

    @ApiOperation(value = "导出扣款类型&处理方式&订单原因配置", httpMethod = "POST")
    @PostMapping("/mode/excel")
    public void exportModeCfg(HttpServletResponse response) {
        ExcelUtil<CfgDiscountTypeMode> util = new ExcelUtil<>(CfgDiscountTypeMode.class);
        List<CfgDiscountTypeMode> data = cfgDiscountTypeModeService.list(null);
        //处理描述字段
        TicketDiscountUtils.converDeductionModeCfgDesc(data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    @ApiOperation(value = "上传扣款类型&处理方式&订单原因配置", httpMethod = "POST")
    @PostMapping("/mode/upload")
    public R<String> uploadModeCfg(@ApiParam(name = "file", value = "客户结算规则模板", required = true)
                                       @RequestParam("file") MultipartFile file) {
        try {
            ExcelUtil<CfgDiscountTypeModeDTO> util = new ExcelUtil<>(CfgDiscountTypeModeDTO.class);
            //从第二行开始读取数据
            List<CfgDiscountTypeModeDTO> excelList = util.importExcel(file.getInputStream(), 0);
            if (CollUtil.isNotEmpty(excelList)) {
                List<CfgDiscountTypeMode> list = excelList.stream()
                        .map(excelItem -> {
                            CfgDiscountTypeMode bean = new CfgDiscountTypeMode();
                            BeanUtil.copyProperties(excelItem, bean, true);
                            return bean;
                        }).toList();

                String checkStr = cfgDiscountTypeModeService.checkData(list, true);
                if (StringUtils.isNotEmpty(checkStr)) {
                    return R.fail(checkStr);
                } else {
                    if (cfgDiscountTypeModeService.saveOrUpdateBatch(list)) {
                        return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
                    }
                    return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
                }
            } else {
                return R.fail(MessageUtil.getMessage(MessageConstant.EXCEL_EMPTY));
            }

        } catch (Exception e) {
            log.error("导入扣款类型&处理方式&订单原因配置数据异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }


    //以下为扣费类型&原因分类设置
    @ApiOperation(value = "查询扣款类型及原因分类关联关系配置", notes = "查询所有扣款类型及原因分类关联关系配置", httpMethod = "GET")
    @GetMapping("/causeCategory/list")
    public R<List<CfgDeductionTypeCauseRelation>> queryAllCauseCategory() {
        List<CfgDeductionTypeCauseRelation> list = deductionTypeCauseRelationService.listAll();
        //处理描述字段
        TicketDiscountUtils.convertDeductionCauseDesc(list);
        return R.ok(list);
    }

    @ApiOperation(value = "保存扣款类型及原因分类关联关系", notes = "保存扣款类型及原因分类关联关系", httpMethod = "POST")
    @PostMapping("/causeCategory")
    public R<String> saveCauseCategory(@RequestBody @Validated @NotNull ValidateList<CfgDeductionTypeCauseRelation> input) {
        //新增时，校验关联关系是否已存在
        String checkStr = deductionTypeCauseRelationService.checkSaveUnique(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        } else {
            if (deductionTypeCauseRelationService.saveOrUpdateBatch(input)) {
                return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
            }
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "根据ID批量删除扣款类型及原因分类关联关系", notes = "根据ID批量删除扣款类型及原因分类关联关系", httpMethod = "DELETE")
    @DeleteMapping("/causeCategory/{ids}")
    public R<String> deleteCauseCategory(@PathVariable Long[] ids) {
        if (deductionTypeCauseRelationService.removeByIds(Arrays.stream(ids).toList())) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
    }

    @ApiOperation(value = "导出扣款类型及原因分类关联关系", httpMethod = "POST")
    @PostMapping("/causeCategory/excel")
    public void exportCauseCategory(HttpServletResponse response) {
        ExcelUtil<CfgDeductionTypeCauseRelation> util = new ExcelUtil<>(CfgDeductionTypeCauseRelation.class);
        List<CfgDeductionTypeCauseRelation> data = deductionTypeCauseRelationService.listAll();
        //处理描述字段
        TicketDiscountUtils.convertDeductionCauseDesc(data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    @ApiOperation(value = "根据id查询扣款类型及原因分类关联关系", httpMethod = "GET")
    @GetMapping(value = "/causeCategoryById/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(deductionTypeCauseRelationService.getOne(
                new LambdaQueryWrapper<CfgDeductionTypeCauseRelation>()
                        .eq(CfgDeductionTypeCauseRelation::getId, id)));
    }

    @ApiOperation(value = "根据流程编码，事业部和扣款类型查询配置的差异承担方", httpMethod = "GET")
    @GetMapping("/bear/{procType}/{deductionTypeCode}")
    public R<List<DicDataDto>> getBearByFilter(@ApiParam(value = "流程编码", required = true)
                                               @PathVariable String procType,
                                               @ApiParam(value = "扣款类型编码", required = true)
                                               @PathVariable String deductionTypeCode) {
        return R.ok(cfgDiscountTypeBearService.getBearByFilter(procType, deductionTypeCode));
    }

    @ApiOperation(value = "根据流程编码和扣款类型查询业务原因", httpMethod = "GET")
    @GetMapping("/mode/{procType}/{deductionTypeCode}")
    public R<List<CfgLoanBusinessReason>> getOrderTypeDataByDeductionType(@ApiParam(value = "流程编码", required = true)
                                                                          @PathVariable String procType,
                                                                          @ApiParam(value = "扣款类型编码", required = true)
                                                                          @PathVariable String deductionTypeCode) {
        return R.ok(cfgDiscountTypeModeService.getOrderTypeDataByDeductionType(procType, deductionTypeCode));
    }


    @ApiOperation(value = "根据票折行项目查询订单原因", notes = "自动带出默认值", httpMethod = "POST")
    @PostMapping("/modeByBillItem")
    public R<List<CfgLoanBusinessReason>> getOrderTypeDataByBillItem(@RequestBody DiffFormBillItem billItem) {
        return R.ok(cfgDiscountTypeModeService.getOrderTypeDataByBillItem(billItem));
    }

}