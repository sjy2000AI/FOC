package cn.wilmar.acrc.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgDiscountFeeMapping;
import cn.wilmar.acrc.domain.CfgMatchContractTerm;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.service.ICfgBillDiscountMrtlShareHeadService;
import cn.wilmar.acrc.service.ICfgDiscountFeeMappingService;
import cn.wilmar.acrc.service.ICfgMatchContractTermService;
import cn.wilmar.acrc.service.IFssc2Service;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 票折配置接口类
 * @Author: xinpu
 * @Date: 2024-12-05 15:28
 * @Version: v1.0
 **/
@Api(tags = "票折配置管理")
@Slf4j
@RestController
@RequestMapping("/bill-cfg")
public class BillDiscountConfigController extends BaseController {

    private final ICfgBillDiscountMrtlShareHeadService billConfigService;
    private final ICfgDiscountFeeMappingService discountFeeMappingService;
    private final ICfgMatchContractTermService cfgMatchContractTermService;
    private final IFssc2Service fssc2Service;
    private final IHandleBillItemService handleBillItemService;

    @Autowired
    public BillDiscountConfigController(ICfgBillDiscountMrtlShareHeadService billConfigService,
                                        ICfgDiscountFeeMappingService discountFeeMappingService,
                                        ICfgMatchContractTermService cfgMatchContractTermService,
                                        IFssc2Service fssc2Service,
                                        IHandleBillItemService handleBillItemService) {
        this.billConfigService = billConfigService;
        this.discountFeeMappingService = discountFeeMappingService;
        this.cfgMatchContractTermService = cfgMatchContractTermService;
        this.fssc2Service = fssc2Service;
        this.handleBillItemService = handleBillItemService;
    }

    @ApiOperation(value = "获取下拉框选项", notes = "加载下拉框选项", httpMethod = "GET")
    @GetMapping("/initData")
    public R<Map<String, List<DicDataDto>>> pageInitData() {
        // 加载字典码：分摊类型，分摊维度
        Map<String, List<DicDataDto>> dicData = DictUtil.getDicData(
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_TYPE,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_DIMENSION,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_TYPE,
                DictConstant.BILL_DISCOUNT_MRTL_SHARE_LIMIT_VALUE_TYPE);
        return R.ok(dicData);
    }

    @ApiOperation(value = "获取分摊配置列表", notes = "获取分摊配置列表", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<CfgBillDiscountMrtlShareDto>> getConfigData() {
        return R.ok(billConfigService.getConfigData());
    }

    @ApiOperation(value = "保存分摊配置", notes = "保存分摊配置", httpMethod = "POST")
    @PostMapping()
    public R<Boolean> saveOrUpdateConfig(@ApiParam(name = "input", value = "配置信息", required = true)
                                         @RequestBody List<CfgBillDiscountMrtlShareDto> input) {
        return R.ok(billConfigService.saveOrUpdateConfig(input));
    }

    @ApiOperation(value = "删除分摊配置", notes = "删除分摊配置", httpMethod = "POST")
    @DeleteMapping()
    public R<Boolean> deleteConfig(@ApiParam(name = "idList", value = "配置id清单", required = true)
                                   @RequestBody List<Long> idList) {
        return R.ok(billConfigService.deleteConfig(idList));
    }

    @ApiOperation(value = "根据配置id校验配置是否在票折中使用", notes = "校验配置是否在票折中使用", httpMethod = "GET")
    @GetMapping("/isUsed/{id}")
    public R<Boolean> checkConfigIsUsed(@ApiParam(name = "id", value = "配置id", required = true)
                                        @PathVariable long id) {
        List<Long> idList = new ArrayList<>();
        idList.add(id);
        List<Long> usedList = billConfigService.checkConfigIsUsed(idList);
        if (CollUtil.isNotEmpty(usedList)) {
            return R.ok(true, "该配置已被使用");
        }
        return R.ok(false, "该配置未使用");
    }

    /**
     * @MethodName: feeMappingInitData
     * @Description: 获取费用映射表下拉框选项
     * @Author: yangmingrui
     * @Date: 2025/8/15 9:51
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>>
     */
    @ApiOperation(value = "获取费用映射表下拉框选项", notes = "加载费用映射表下拉框选项", httpMethod = "GET")
    @GetMapping("/feeMapping/initData")
    public R<Map<String, List<DicDataDto>>> feeMappingInitData() {
        // 加载字典码：扣款方式
        Map<String, List<DicDataDto>> dicData = DictUtil.getDicData(DiscountConstant.DICT_DEDUCTION_METHOD);
        return R.ok(dicData);
    }

    /**
     * @MethodName: getFeeMappingList
     * @Description: 查询费用映射表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:25
     * @param: input
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.CfgDiscountFeeMapping>>
     */
    @ApiOperation(value = "查询费用映射表信息", notes = "查询费用映射表信息", httpMethod = "POST")
    @PostMapping("/feeMapping")
    public R<List<CfgDiscountFeeMapping>> getFeeMappingList(@ApiParam(name = "input", value = "查询条件", required = true)
                                                            @RequestBody CfgDiscountFeeMapping input) {
        List<CfgDiscountFeeMapping> data = discountFeeMappingService.queryFeeMapping(input);
        TicketDiscountUtils.convertCfgFeeMappingDesc(true, data);
        return R.ok(data);
    }

    /**
     * @MethodName: saveFeeMapping
     * @Description: 新增费用映射表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:26
     * @param: input
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "新增费用映射表信息", notes = "新增费用映射表信息", httpMethod = "PUT")
    @Log(title = "新增费用映射表信息", businessType = BusinessType.UPDATE)
    @PutMapping("/feeMapping")
    public R<String> saveFeeMapping(@ApiParam(name = "input", value = "配置信息", required = true)
                                    @RequestBody List<CfgDiscountFeeMapping> input) {
        String checkStr = discountFeeMappingService.checkData(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        if (discountFeeMappingService.saveOrUpdateBatch(input)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }

    /**
     * @MethodName: deleteFeeMapping
     * @Description: 删除费用映射表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:31
     * @param: ids
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "删除费用映射表信息", notes = "删除费用映射表信息", httpMethod = "DELETE")
    @DeleteMapping("/feeMapping/{ids}")
    @Log(title = "删除费用映射表信息", businessType = BusinessType.DELETE)
    public R<Boolean> deleteFeeMapping(@ApiParam(value = "ID数组", required = true) @PathVariable Long[] ids) {
        return R.ok(discountFeeMappingService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * @MethodName: exportModeCfg
     * @Description: 导出费用映射表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:33
     * @param: response
     */
    @ApiOperation(value = "导出费用映射表信息", httpMethod = "POST")
    @PostMapping("/feeMapping/excel")
    public void exportFeeMapping(HttpServletResponse response) {
        ExcelUtil<CfgDiscountFeeMapping> util = new ExcelUtil<>(CfgDiscountFeeMapping.class);
        List<CfgDiscountFeeMapping> data = discountFeeMappingService.list();
        //处理描述字段
        TicketDiscountUtils.convertCfgFeeMappingDesc(true, data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    /**
     * @MethodName: uploadFeeMapping
     * @Description: 上传费用映射表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 21:43
     * @param: file
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "上传费用映射表信息", httpMethod = "POST")
    @PostMapping("/feeMapping/upload")
    public R<String> uploadFeeMapping(@ApiParam(name = "file", value = "费用映射表模板", required = true)
                                      @RequestParam("file") MultipartFile file) {
        try {
            ExcelUtil<CfgDiscountFeeMappingDTO> util = new ExcelUtil<>(CfgDiscountFeeMappingDTO.class);
            //从第二行开始读取数据
            List<CfgDiscountFeeMappingDTO> excelList = util.importExcel(file.getInputStream(), 0);
            if (CollUtil.isNotEmpty(excelList)) {
                List<CfgDiscountFeeMapping> list = excelList.stream()
                        .map(excelItem -> {
                            CfgDiscountFeeMapping bean = new CfgDiscountFeeMapping();
                            BeanUtil.copyProperties(excelItem, bean, true);
                            return bean;
                        }).toList();

                String checkStr = discountFeeMappingService.checkData(list);
                if (StringUtils.isNotEmpty(checkStr)) {
                    return R.fail(checkStr);
                }
                if (discountFeeMappingService.saveOrUpdateBatch(list)) {
                    return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
                }
                return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            } else {
                return R.fail(MessageUtil.getMessage(MessageConstant.EXCEL_EMPTY));
            }
        } catch (Exception e) {
            log.error("导入费用映射表信息数据异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }

    /**
     * @MethodName: mtchContractInitData
     * @Description: 获取匹配合同条款配置表下拉框选项
     * @Author: yangmingrui
     * @Date: 2025/8/15 10:27
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>>
     */
    @ApiOperation(value = "获取匹配合同条款配置表下拉框选项", notes = "加载匹配合同条款配置表下拉框选项", httpMethod = "GET")
    @GetMapping("/mtchContract/initData")
    public R<Map<String, List<DicDataDto>>> mtchContractInitData() {
        // 加载字典码：匹配维度
        Map<String, List<DicDataDto>> dicData = DictUtil.getDicData(DiscountConstant.MATCH_DIMENSION);
        return R.ok(dicData);
    }

    /**
     * @MethodName: getFeeMappingList
     * @Description: 查询匹配合同条款配置表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:01
     * @param: input
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.CfgMatchContractTerm>>
     */
    @ApiOperation(value = "查询匹配合同条款配置表信息", notes = "查询匹配合同条款配置表信息", httpMethod = "POST")
    @PostMapping("/mtchContract")
    public R<List<CfgMatchContractTerm>> getMtchContractList(@ApiParam(name = "input", value = "查询条件", required = true)
                                                             @RequestBody CfgMatchContractTerm input) {
        List<CfgMatchContractTerm> data = cfgMatchContractTermService.queryMtchContract(input);
        TicketDiscountUtils.convertCfgMtchContractDesc(true, data);
        return R.ok(data);
    }

    /**
     * @MethodName: saveMtchContract
     * @Description: 新增匹配合同条款配置表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:03
     * @param: input
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "新增匹配合同条款配置表信息", notes = "新增匹配合同条款配置表信息", httpMethod = "PUT")
    @Log(title = "新增匹配合同条款配置表信息", businessType = BusinessType.UPDATE)
    @PutMapping("/mtchContract")
    public R<String> saveMtchContract(@ApiParam(name = "input", value = "配置信息", required = true)
                                      @RequestBody List<CfgMatchContractTerm> input) {
        String checkStr = cfgMatchContractTermService.checkData(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        if (cfgMatchContractTermService.saveOrUpdateBatch(input)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }

    /**
     * @MethodName: deleteFeeMapping
     * @Description: 删除匹配合同条款配置表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:03
     * @param: ids
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "删除匹配合同条款配置表信息", notes = "删除匹配合同条款配置表信息", httpMethod = "DELETE")
    @DeleteMapping("/mtchContract/{ids}")
    @Log(title = "删除匹配合同条款配置表信息", businessType = BusinessType.DELETE)
    public R<Boolean> deleteMtchContract(@ApiParam(value = "ID数组", required = true) @PathVariable Long[] ids) {
        return R.ok(cfgMatchContractTermService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * @MethodName: exportMtchContract
     * @Description: 导出匹配合同条款配置表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:03
     * @param: response
     * @return: void
     */
    @ApiOperation(value = "导出匹配合同条款配置表信息", httpMethod = "POST")
    @PostMapping("/mtchContract/excel")
    public void exportMtchContract(HttpServletResponse response) {
        ExcelUtil<CfgMatchContractTerm> util = new ExcelUtil<>(CfgMatchContractTerm.class);
        List<CfgMatchContractTerm> data = cfgMatchContractTermService.list();
        //处理描述字段
        TicketDiscountUtils.convertCfgMtchContractDesc(true, data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    /**
     * @MethodName: uploadMtchContract
     * @Description: 上传匹配合同条款配置表信息
     * @Author: yangmingrui
     * @Date: 2025/8/14 22:06
     * @param: file
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @ApiOperation(value = "上传匹配合同条款配置表信息", httpMethod = "POST")
    @PostMapping("/mtchContract/upload")
    public R<String> uploadMtchContract(@ApiParam(name = "file", value = "匹配合同条款配置表模板", required = true)
                                        @RequestParam("file") MultipartFile file) {
        try {
            ExcelUtil<CfgMatchContractTermDTO> util = new ExcelUtil<>(CfgMatchContractTermDTO.class);
            //从第二行开始读取数据
            List<CfgMatchContractTermDTO> excelList = util.importExcel(file.getInputStream(), 0);
            if (CollUtil.isNotEmpty(excelList)) {
                List<CfgMatchContractTerm> list = excelList.stream()
                        .map(excelItem -> {
                            CfgMatchContractTerm bean = new CfgMatchContractTerm();
                            BeanUtil.copyProperties(excelItem, bean, true);
                            return bean;
                        }).toList();

                String checkStr = cfgMatchContractTermService.checkData(list);
                if (StringUtils.isNotEmpty(checkStr)) {
                    return R.fail(checkStr);
                }
                if (cfgMatchContractTermService.saveOrUpdateBatch(list)) {
                    return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
                }
                return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
            } else {
                return R.fail(MessageUtil.getMessage(MessageConstant.EXCEL_EMPTY));
            }
        } catch (Exception e) {
            log.error("导入匹配合同条款配置表数据异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }

    /**
     * 查询费用投入小类
     *
     * @param littleCostTypeTxt 费用投入小类描述
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/8/18 13:12
     */
    @GetMapping("/feeMapping/littleCostType")
    public R<List<MasterData>> getLittleCostType(@RequestParam(required = false) String littleCostTypeTxt) {
        //获取当前年份
        int year = DateUtil.thisYear();
        return R.ok(handleBillItemService.getLittleCostType(year + "", littleCostTypeTxt));
    }

}
