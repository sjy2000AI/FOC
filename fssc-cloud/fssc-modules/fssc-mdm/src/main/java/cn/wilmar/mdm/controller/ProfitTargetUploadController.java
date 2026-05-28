package cn.wilmar.mdm.controller;

import cn.wilmar.mdm.constant.LineCategoryDictConstants;
import cn.wilmar.mdm.domain.dto.UploadResult;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import cn.wilmar.mdm.prft.dto.CapacityReadDto;
import cn.wilmar.mdm.prft.dto.EnterpriseBudgetReadDto;
import cn.wilmar.mdm.prft.dto.GroupFinanceReadDto;
import cn.wilmar.mdm.service.ILineCategoryDictService;
import cn.wilmar.mdm.service.IProfitTargetUploadService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 利润目标达成 - 数据上传与模板下载。
 * 三个独立 Excel 模板对应三个上传入口；模板下载复用 common-core 的 EasyExcelUtil.importTemplateEasyExcel。
 */
@Api(tags = "利润目标达成-数据上传")
@RestController
@RequestMapping("/profitTargetUpload")
public class ProfitTargetUploadController extends BaseController {

    private final IProfitTargetUploadService uploadService;
    private final ILineCategoryDictService lineCategoryDictService;

    public ProfitTargetUploadController(IProfitTargetUploadService uploadService,
                                       ILineCategoryDictService lineCategoryDictService) {
        this.uploadService = uploadService;
        this.lineCategoryDictService = lineCategoryDictService;
    }

    @ApiOperation("利润预算达成-集团财务上传")
    @PostMapping("/groupFinance")
    public R<UploadResult> uploadGroupFinance(
            @ApiParam("上传文件（.xlsx）") @RequestParam("file") MultipartFile file,
            @ApiParam("年度期间，如 2025") @RequestParam(value = "period", required = false) String period) {
        UploadResult result = uploadService.upload(UploadEntryEnum.GROUP_FINANCE, file, period);
        return R.ok(result);
    }

    @ApiOperation("利润预算达成-企业上传")
    @PostMapping("/enterpriseBudget")
    public R<UploadResult> uploadEnterpriseBudget(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "period", required = false) String period) {
        UploadResult result = uploadService.upload(UploadEntryEnum.ENTERPRISE_BUDGET, file, period);
        return R.ok(result);
    }

    @ApiOperation("产能利用率-企业上传")
    @PostMapping("/enterpriseCapacity")
    public R<UploadResult> uploadEnterpriseCapacity(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "period", required = false) String period) {
        UploadResult result = uploadService.upload(UploadEntryEnum.ENTERPRISE_CAPACITY, file, period);
        return R.ok(result);
    }

    @ApiOperation("下载模板-利润预算达成集团财务上传")
    @GetMapping("/template/groupFinance")
    public void downloadTemplateGroupFinance(HttpServletResponse response) throws IOException {
        EasyExcelUtil<GroupFinanceReadDto> util = new EasyExcelUtil<>(GroupFinanceReadDto.class);
        util.importTemplateEasyExcel(response, "利润预算达成-集团财务上传");
    }

    @ApiOperation("下载模板-利润预算达成企业上传")
    @GetMapping("/template/enterpriseBudget")
    public void downloadTemplateEnterpriseBudget(HttpServletResponse response) throws IOException {
        List<String> lineCategories = lineCategoryDictService.getOrderedLabels(
                LineCategoryDictConstants.DICT_TYPE_PROFIT_BUDGET_UPLOAD);
        List<EnterpriseBudgetReadDto> rows = new ArrayList<>();
        for (String value : lineCategories) {
            EnterpriseBudgetReadDto dto = new EnterpriseBudgetReadDto();
            dto.setLineCategory(value);
            rows.add(dto);
        }
        EasyExcelUtil<EnterpriseBudgetReadDto> util = new EasyExcelUtil<>(EnterpriseBudgetReadDto.class);
        if (rows.isEmpty()) {
            util.importTemplateEasyExcel(response, "利润预算达成-企业上传");
        } else {
            util.exportEasyExcel(response, rows, "利润预算达成-企业上传");
        }
    }

    @ApiOperation("下载模板-产能利用率")
    @GetMapping("/template/enterpriseCapacity")
    public void downloadTemplateEnterpriseCapacity(HttpServletResponse response) throws IOException {
        List<String> lineCategories = lineCategoryDictService.getOrderedLabels(
                LineCategoryDictConstants.DICT_TYPE_CAPACITY_UTILIZATION);
        List<CapacityReadDto> rows = new ArrayList<>();
        for (String value : lineCategories) {
            CapacityReadDto dto = new CapacityReadDto();
            dto.setLineCategory(value);
            rows.add(dto);
        }
        EasyExcelUtil<CapacityReadDto> util = new EasyExcelUtil<>(CapacityReadDto.class);
        if (rows.isEmpty()) {
            util.importTemplateEasyExcel(response, "产能利用率");
        } else {
            util.exportEasyExcel(response, rows, "产能利用率");
        }
    }
}
