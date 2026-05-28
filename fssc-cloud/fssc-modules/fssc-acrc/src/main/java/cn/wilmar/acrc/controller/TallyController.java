package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.DiffFormTally;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.vo.DiffFormTallyExportVO;
import cn.wilmar.acrc.domain.vo.TallyVo;
import cn.wilmar.acrc.service.IDiffFormTallyService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 未理货数据接口
 * @Author: xinpu
 * @Date: 2024-01-03 16:43
 * @Version: v1.0
 **/
@Api(tags = "未理货数据接口")
@RestController
@RequestMapping("tally")
public class TallyController extends BaseController {
    private final IDiffFormTallyService tallyService;

    @Autowired
    public TallyController(IDiffFormTallyService tallyService) {
        this.tallyService = tallyService;
    }

    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET")
    @GetMapping("/pageInitData")
    public R<Map<String, List<DicDataDto>>> getPageInitData() {
        return R.ok(DictUtil.getDicData(DictConstant.ARCR_YES_NO, DictConstant.TALLY_STATUS));
    }

    @ApiOperation(value = "生成单据", httpMethod = "POST")
    @PostMapping("/form")
    @Log(title = "生成未理货单据", businessType = BusinessType.INSERT)
    public R createForm(@ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
                        @RequestBody @Validated TallyVo data) throws Exception {
        // 保存业务数据
        if (tallyService.createForm(data)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "根据业务单号删除单据", httpMethod = "DELETE")
    @DeleteMapping("/form/{businessId}")
    @Log(title = "删除未理货单据", businessType = BusinessType.DELETE)
    public R delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                    @PathVariable("businessId") String businessId) {
        if (tallyService.delDataByBusinessId(businessId)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        } else {
            return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
        }
    }

    @ApiOperation(value = "变更单据（含新增和更新）", httpMethod = "POST")
    @PostMapping("/items")
    @Log(title = "变更未理货单据（含新增和更新）", businessType = BusinessType.UPDATE)
    public R saveAndUpdateItem(@ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
                               @RequestBody @Validated ValidateList<DiffFormTally> data) {
        // 保存业务数据
        if (tallyService.saveAndUpdateItem(data)) {
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            return R.fail(false, MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    @ApiOperation(value = "根据业务单号查询单据-分页", httpMethod = "POST")
    @PostMapping("/items/{businessId}/{dataType}")
    public TableDataInfo<DiffFormTally> searchItemData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                       @PathVariable("businessId") String businessId,
                                                       @ApiParam(name = "dataType", value = "单据类型", required = true)
                                                       @PathVariable("dataType") String dataType,
                                                       @ApiParam(name = "filters", value = "过滤参数")
                                                       @RequestBody Map<String, MultiVauleFilterVo> filters) {
        // 分页查询
        startPage();
        return getDataTable(tallyService.searchDataByBusinessId(businessId, dataType, filters));
    }

    @ApiOperation(value = "刷新理货状态", httpMethod = "PUT")
    @PutMapping("/tallyStatus/{businessId}")
    @Log(title = "刷新理货状态", businessType = BusinessType.UPDATE)
    public R synTallyStatus(@ApiParam(name = "businessId", value = "业务单号", required = true)
                            @PathVariable("businessId") String businessId) {
        return tallyService.synchronizeTallyStatus(businessId);
    }

    @ApiOperation(value = "未理货流程结束前校验", httpMethod = "GET")
    @GetMapping("/verification/{businessId}")
    @Log(title = "未理货流程结束前校验", businessType = BusinessType.OTHER)
    public R verifyProcData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                            @PathVariable("businessId") String businessId) {
        // 单据行项目理货状态非已ZDF数量
        int count = tallyService.searchNotTallyData(businessId);
        if (count == 0) {
            return R.ok();
        } else {
            return R.fail(MessageUtil.getMessageParam(MessageConstant.TALLY_PROC_END_FAILED, count));
        }
    }

    @ApiOperation(value = "导出Excle", httpMethod = "POST")
    @PostMapping("/excel/{businessId}/{dataType}")
    @Log(title = "导出未理货", businessType = BusinessType.EXPORT)
    public void exportData(HttpServletResponse response,
                           @ApiParam(name = "businessId", value = "业务单号", required = true)
                           @PathVariable("businessId") String businessId,
                           @ApiParam(name = "dataType", value = "数据类型", required = true)
                           @PathVariable("dataType") String dataType,
                           @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                           @RequestBody DiffFormTallyExportVO body) {
        // 获取理货状态字典码
        List<DicDataDto> tallyStatusDicData = DictUtil.getDicData(DictConstant.TALLY_STATUS).get(StringUtils.toCamelCase(DictConstant.TALLY_STATUS));
        Map<String, String> tallyStatusMap = tallyStatusDicData.stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
        ExcelUtil<DiffFormTally> util = new ExcelUtil<>(DiffFormTally.class);
        // 默认勾选数据
        String sheetName = "勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<DiffFormTally> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "所有数据";
            // 根据业务单号查询行项目数据
            data = tallyService.searchDataByBusinessId(businessId, dataType, null);
            // 循环赋值理货状态描述
            data.forEach(item -> item.setTallyStatus(tallyStatusMap.get(item.getTallyStatus())));
        }
        //获取不需要导出的列
        List<String> hideColumns = util.getHideColumns(DiffFormTally.class, columns);
        util.hideColumn(hideColumns.toArray(new String[0]));
        util.exportExcel(response, data, sheetName);
    }
}
