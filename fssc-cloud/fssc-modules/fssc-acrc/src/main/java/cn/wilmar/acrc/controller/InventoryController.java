package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.InventoryConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.InventoryFormDTO;
import cn.wilmar.acrc.domain.vo.DiffFormInventoryItemExportVO;
import cn.wilmar.acrc.domain.vo.InventoryFormVO;
import cn.wilmar.acrc.domain.vo.InventoryQueryVO;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormInventoryItemService;
import cn.wilmar.acrc.service.IDiffFormInventoryService;
import cn.wilmar.acrc.util.InventoryUtils;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.wilmar.acrc.constant.MessageConstant.*;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.controller
 * @ClassName: InventoryController
 * @Description: 盘盈亏流程Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-19 16:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-19 16:07
 * @Comments: 盘盈亏流程Controller
 * @version: V1.0
 */
@Api(tags = "盘盈亏流程接口")
@RestController
@RequestMapping("/inventory")
public class InventoryController extends BaseController {

    @Autowired
    IDiffFormInventoryService inventoryService;

    @Autowired
    ICommCcpHeadService headService;

    @Autowired
    IDiffFormInventoryItemService inventoryItemService;

    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET", notes = "加载下拉框选择项信息")
    @GetMapping("/pageInitData/{bukrs}")
    public R<Map<String, List<DicDataDto>>> getPageInitData(
            @ApiParam(name = "bukrs", value = "公司代码", required = true)
            @PathVariable("bukrs") String bukrs) {
        return R.ok(inventoryService.getPageInitData(bukrs));
    }

    @ApiOperation(value = "获取所有下拉框选项数据", httpMethod = "GET", notes = "获取所有下拉框选项数据")
    @GetMapping("/dropDownOptions")
    public R<Map<String, List<DicDataDto>>> getDropDownOptions() {
        return R.ok(inventoryService.getPageInitData(null));
    }

    /**
     * @MethodName: createForm
     * @Description: 创建盘盈亏单据
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:14
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @Log(title = "生成盘盈亏单据", businessType = BusinessType.INSERT)
    @ApiOperation(value = "生成盘盈亏单据", httpMethod = "POST", notes = "传入完整的抬头及行项目明细，创建单据，不触发流程")
    @PostMapping("/form")
    public R<Boolean> createForm(
            @ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
            @RequestBody @Validated InventoryFormVO data) {
        CommCcpHead head = data.getHead();
        List<DiffFormInventoryItem> itemList = data.getItems();
        try {
            // 保存单据
            if (headService.save(head)) {
                // 赋值业务单号
                String businessId = head.getBusinessId();
                itemList.forEach(itemBean -> itemBean.setBusinessId(businessId));
                inventoryItemService.saveOrUpdate(itemList);
                return R.ok(true, MessageUtil.getMessage(SAVE_SUCCESS));
            } else {
                return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, ""));
            }
        } catch (Exception e) {
            return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "保存盘盈亏单据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "保存盘盈亏单据", httpMethod = "POST", notes = "传入玩整的抬头及行项目明细，更新数据")
    @PostMapping("/saveForm")
    public R<Boolean> saveForm(
            @ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
            @RequestBody InventoryFormVO data) {
        CommCcpHead head = data.getHead();
        List<DiffFormInventoryItem> itemList = data.getItems();
        try {
            // 保存单据
            if (headService.saveOrUpdate(head)) {
                if (CollUtil.isNotEmpty(itemList)) {
                    inventoryItemService.saveOrUpdate(itemList);
                }
                return R.ok(true, MessageUtil.getMessage(SAVE_SUCCESS));
            } else {
                return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, ""));
            }
        } catch (Exception e) {
            return R.fail(false, MessageUtil.getMessageParam(SAVE_FAILED, e.getMessage()));
        }
    }

    /**
     * @MethodName: delete
     * @Description: 根据单据号删除盘盈亏单据
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:14
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @Log(title = "根据业务单号删除盘盈亏单据", businessType = BusinessType.DELETE)
    @ApiOperation(value = "根据业务单号删除单据", httpMethod = "DELETE", notes = "根据单据号删除单据")
    @DeleteMapping("/form/{businessId}")
    public R<Boolean> delete(@ApiParam(name = "businessId", value = "业务单号", required = true)
                             @PathVariable("businessId") String businessId) {
        if (headService.delHeadByBusinessId(businessId)) {
            int i = inventoryItemService.deleteByBusinessId(businessId);
            if (i >= 0) {
                return R.ok(true, MessageUtil.getMessage(DELETE_SUCCESS));
            } else {
                return R.fail(false, MessageUtil.getMessage(DELETE_FAILED));
            }
        } else {
            return R.fail(false, MessageUtil.getMessage(DELETE_FAILED));
        }
    }

    /**
     * @MethodName: searchForm
     * @Description: 根据业务单号查询盘盈亏单据
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:24
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.InventoryFormDTO>
     */
    @ApiOperation(value = "根据单据号查询单据信息", httpMethod = "GET", notes = "查询整个盘盈亏单据信息，包括抬头及行项目明细")
    @GetMapping("/form/{businessId}")
    public R<InventoryFormDTO> searchForm(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                          @PathVariable("businessId") String businessId) {
        InventoryFormDTO output = new InventoryFormDTO();
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(head)) {
            output.setHead(head);
            // 分页查询
            startPage();
            output.setItems(getDataTable(inventoryItemService.searchByBusinessId(businessId)));
            return R.ok(output);
        } else {
            return R.fail(MessageUtil.getMessageParam(SEARCH_FAILED, businessId));
        }
    }

    @ApiOperation(value = "根据单据号查询单据抬头信息", httpMethod = "GET", notes = "仅包含抬头信息")
    @GetMapping("/head/{businessId}")
    public R<CommCcpHead> searchFormHead(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                         @PathVariable("businessId") String businessId) {
        return R.ok(headService.searchHeadByBusinessId(businessId));
    }

    @ApiOperation(value = "根据业务单号查询行项目明细", httpMethod = "POST", notes = "仅包含行项目明细信息")
    @PostMapping("/items/{businessId}")
    public TableDataInfo<DiffFormInventoryItem> searchFormItems(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                @PathVariable("businessId") String businessId,
                                                                @ApiParam(name = "filters", value = "过滤参数")
                                                                @RequestBody Map<String, MultiVauleFilterVo> filters) {
        // 分页查询行项目数据
        startPage();
        return getDataTable(inventoryItemService.searchByBusinessId(businessId, filters));
    }

    /**
     * @MethodName: update
     * @Description: 更新盘盈亏单据信息
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:34
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @Log(title = "更新盘盈亏单据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "更新单据", httpMethod = "PUT", notes = "入参包含整个盘盈亏单据信息，包括抬头及行项目明细")
    @PutMapping("/form")
    public R<Boolean> update(@ApiParam(name = "data", value = "表单数据，包含表头和行项目", required = true)
                             @RequestBody @Validated InventoryFormVO data) {
        CommCcpHead head = data.getHead();
        List<DiffFormInventoryItem> itemList = data.getItems();
        try {
            if (headService.updateById(head)) {
                inventoryItemService.saveOrUpdate(itemList);
                return R.ok(true, MessageUtil.getMessageParam(StacConstant.UPDATE_SUCCESS, ""));
            } else {
                return R.fail(false, MessageUtil.getMessageParam(StacConstant.UPDATE_FAILED, ""));
            }
        } catch (Exception e) {
            return R.fail(false, MessageUtil.getMessageParam(StacConstant.UPDATE_FAILED, e.getMessage()));
        }
    }

    @Log(title = "更新盘盈亏抬头数据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "更新盘盈亏抬头数据", httpMethod = "PUT", notes = "更新盘盈亏抬头数据")
    @PutMapping("/head")
    public R<Boolean> updateHeadData(@ApiParam(name = "data", value = "待更新数据", required = true)
                                     @RequestBody @Validated CommCcpHead head) {
        return R.ok(headService.updateById(head), MessageUtil.getMessageParam(StacConstant.UPDATE_SUCCESS, ""));
    }

    @Log(title = "更新盘盈亏明细数据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "更新盘盈亏明细数据", httpMethod = "PUT", notes = "更新盘盈亏行项目明细数据")
    @PutMapping("/item")
    public R<Boolean> updateItemData(@ApiParam(name = "data", value = "待更新数据", required = true)
                                     @RequestBody ValidateList<DiffFormInventoryItem> data) {
        if (inventoryItemService.saveOrUpdateBatch(data)) {
            return R.ok(true, MessageUtil.getMessage(SAVE_SUCCESS));
        } else {
            return R.ok(false, MessageUtil.getMessage(SAVE_FAILED));
        }
    }

    @Log(title = "提交时更新盘盈亏明细数据", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "提交时更新盘盈亏明细数据", httpMethod = "PUT", notes = "提交单据，并触发流程")
    @PutMapping("/submitItem")
    public R<Boolean> submitItem(@ApiParam(name = "data", value = "待更新数据", required = true)
                                 @RequestBody @Validated ValidateList<DiffFormInventoryItem> data) {
        String businessId = "";
        try {
            if (CollUtil.isNotEmpty(data)) {
                businessId = data.getFirst().getBusinessId();
                return inventoryService.submitForm(businessId, data);
            } else {
                String msg = MessageUtil.getMessage(
                        StacConstant.DELIMITER, INVENTORY_ITEM, AcrcRuleConstant.CAN_NOT_EMPTY);
                return R.fail(false, msg);
            }
        } catch (Exception e) {
            return R.fail(false, MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId, e.getMessage()));
        }
    }

    @Log(title = "删除盘盈亏明细数据", businessType = BusinessType.DELETE)
    @ApiOperation(value = "删除盘盈亏明细数据", httpMethod = "DELETE", notes = "删除盘盈亏明细数据")
    @DeleteMapping("/item")
    public R<Boolean> removeItem(@ApiParam(name = "data", value = "待删除数据", required = true)
                                 @RequestBody ValidateList<DiffFormInventoryItem> data) {
        String checkStr = inventoryService.checkInventory(InventoryConstant.VERIFICATION_SCENARIO_DELETE, null, data);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.ok(false, checkStr);
        } else {
            if (inventoryItemService.removeBatchByIds(data)) {
                return R.ok(true, MessageUtil.getMessage(DELETE_SUCCESS));
            } else {
                return R.ok(false, MessageUtil.getMessage(DELETE_FAILED));
            }
        }
    }

    /**
     * @MethodName: executeInventory
     * @Description: 执行盘盈亏操作
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:56
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    @Log(title = "调用盘盈亏接口", businessType = BusinessType.OTHER)
    @ApiOperation(value = "盘盈亏操作", httpMethod = "POST", notes = "调用SAP接口执行盘盈亏操作")
    @PostMapping("/sapWs/{businessId}")
    public R<Boolean> executeInventory(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable("businessId") String businessId) {
        CommCcpHead commHead = headService.searchHeadByBusinessId(businessId);
        List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(commHead) && CollUtil.isNotEmpty(itemList)) {
            return inventoryService.excuteSapInventory(commHead, itemList);
        } else {
            String msg = MessageUtil.getMessage(
                    StacConstant.DELIMITER, MessageConstant.INVENTORY_ALL, AcrcRuleConstant.CAN_NOT_EMPTY);
            return R.ok(false, msg);
        }
    }

    /**
     * @MethodName: handleInventoryWsResponse
     * @Description: 处理盘盈亏WS响应
     * @Author: yangmingrui
     * @Date: 2024/3/25 10:07
     * @param: sapIdocStatusList
     * @return: boolean
     */
    @ExiLog(title = "处理盘盈亏WS响应", type = InterfaceType.SAP_STATUS)
    @ApiOperation(value = "处理盘盈亏WS响应", httpMethod = "POST", notes = "处理盘盈亏SAP返回结果")
    @PostMapping("/wsResult")
    R<Boolean> handleInventoryWsResponse(@ApiParam(name = "sapIdocStatusList", value = "盘盈亏接口返回结果", required = true)
                                         @RequestBody List<SapIdocStatusData> sapIdocStatusList) {
        return inventoryService.handleInventoryWsResponse(sapIdocStatusList);
    }

    @Log(title = "导出盘盈亏行项目", businessType = BusinessType.EXPORT)
    @ApiOperation(value = "导出行项目明细Excel", httpMethod = "POST", notes = "导出行项目明细Excel,勾选数据时，仅导出勾选数据，否则导出所有")
    @PostMapping("/excel/{businessId}")
    public void exportItemData(HttpServletResponse response,
                               @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId,
                               @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                               @RequestBody DiffFormInventoryItemExportVO body) {
        ExcelUtil<DiffFormInventoryItem> util = new ExcelUtil<>(DiffFormInventoryItem.class);
        // 默认勾选数据
        String sheetName = "盘盈亏明细-勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<DiffFormInventoryItem> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "盘盈亏明细-所有数据";
            // 根据业务单号查询行项目数据
            data = inventoryItemService.searchByBusinessId(businessId);
            //处理描述字段
            if (CollUtil.isNotEmpty(data)) {
                Map<String, String> diffTypeMap = InventoryUtils.getDiffTypeMap();
                Map<String, String> ocTypeMap = InventoryUtils.getOcTypeMap();
                AtomicInteger idx = new AtomicInteger(1);
                data.forEach(item -> {
                    item.setItemNo(idx.getAndIncrement());
                    item.setDiffTypeTxt(diffTypeMap.getOrDefault(item.getDiffType(), ""));
                    item.setOcTypeTxt(ocTypeMap.getOrDefault(item.getOcType(), ""));
                });
            }
        }
        //获取不需要导出的列
        List<String> hideColumns = util.getHideColumns(DiffFormInventoryItem.class, columns);
        util.hideColumn(hideColumns.toArray(new String[0]));
        util.exportExcel(response, data, sheetName);
    }

    @Log(title = "盘盈亏前校验", businessType = BusinessType.OTHER)
    @ApiOperation(value = "盘盈亏前校验", httpMethod = "GET", notes = "盘盈亏提交流程前校验")
    @GetMapping("/verification/{businessId}")
    public R checkBeforeSubmit(@ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId) {
        // 根据业务单号查询行项目数据
        CommCcpHead commHead = headService.searchHeadByBusinessId(businessId);
        List<DiffFormInventoryItem> data = inventoryItemService.searchFromMaster(businessId);
        if (ObjectUtil.isNotEmpty(commHead) && CollUtil.isNotEmpty(data)) {
            String checkStr = inventoryService.checkInventory(InventoryConstant.VERIFICATION_SCENARIO_SUBMIT, commHead, data);
            if (StringUtils.isNotEmpty(checkStr)) {
                return R.ok(checkStr);
            }
        }
        return R.ok();
    }

    @ApiOperation(value = "查询可盘盈亏数据", httpMethod = "POST", notes = "页面弹窗，查询所有可用于盘盈亏的数据")
    @PostMapping("/searchInventoryData/")
    public TableDataInfo<AcrcFormSapData> getDataForInventory(
            @ApiParam(name = "queryVO", value = "盘盈亏查询条件", required = true)
            @RequestBody InventoryQueryVO queryVO) {
        CommCcpHead commHead = headService.searchHeadByBusinessId(queryVO.getBusinessId());
        List<AcrcFormSapData> list = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(commHead)) {
            list = inventoryService.getDataForInventory(commHead, queryVO);
        }
        //封装成指定格式
        TableDataInfo<AcrcFormSapData> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setMsg("查询成功");
        rspData.setTotal(CollUtil.isNotEmpty(list) ? list.size() : 0);
        return rspData;
    }
}
