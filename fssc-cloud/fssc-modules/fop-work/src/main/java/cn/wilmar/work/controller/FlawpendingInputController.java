package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.dto.FlawpendingInputDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.FlawpendingInput;
import cn.wilmar.work.service.IFlawpendingInputService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵导入Controller
 * 
 * @author lujunda
 * @date 2025-05-28
 */
@Api("瑕疵导入")
@RestController
@RequestMapping("/FlawpendingInput")
public class FlawpendingInputController extends BaseController
{
    @Autowired
    private IFlawpendingInputService flawpendingInputService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingInput flawpendingInput)
    {
        startPage();
        List<FlawpendingInput> list = flawpendingInputService.selectFlawpendingInputList(flawpendingInput);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingInputService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "瑕疵导入", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingInput flawpendingInput)
    {
        List<FlawpendingInput> list = flawpendingInputService.selectFlawpendingInputListEx(flawpendingInput);
        ExcelUtil<FlawpendingInput> util = new ExcelUtil<FlawpendingInput>(FlawpendingInput.class);
        util.exportExcel(response, list, "瑕疵导入数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingInputService.selectFlawpendingInputById(id));
    }

    @ApiOperation("新增")
    @Log(title = "瑕疵导入", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingInput flawpendingInput)
    {
        return toAjax(flawpendingInputService.saveOrUpdate(flawpendingInput));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵导入", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingInput flawpendingInput)
    {
        try{
            boolean b = flawpendingInputService.updateById(flawpendingInput);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵导入", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    public AjaxResult removeByDocumentNumbers(@RequestBody Map<String, List<String>> param) {
        List<String> documentNumbers = param.get("documentNumbers");
        boolean success = flawpendingInputService.removeByDocumentNumbers(documentNumbers);
        return toAjax(success ? 1 : 0);
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {

        ExcelUtil<FlawpendingInput> util = new ExcelUtil<>(FlawpendingInput.class);
        util.importTemplateExcel(response, "瑕疵导入数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵导入", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        // 1. 使用 ExcelUtil 读取数据
        ExcelUtil<FlawpendingInput> util = new ExcelUtil<>(FlawpendingInput.class);
        // 第一行是标题行
        List<FlawpendingInput> dataList = util.importExcel("导入数据模板",file.getInputStream(),1);
        // 6. 获取操作人用户名
        String operName = FopSecurityUtils.getUsername();
        // 7. 调用服务层导入数据
        String message = flawpendingInputService.importFlawpendingInput(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("批量更新瑕疵导入数据")
    @Log(title = "瑕疵导入", businessType = BusinessType.UPDATE)
    @PostMapping("/batchUpdate")
    public AjaxResult batchUpdate(@RequestBody Map<String, List<FlawpendingInputDTO>> param) {
        List<FlawpendingInputDTO> dtoList = param.get("list");

        int count = flawpendingInputService.batchUpdateFlawpendingInputsFromDTO(dtoList);
        return toAjax(count);
    }

    @ApiOperation("提交瑕疵数据进入流程")
    @Log(title = "瑕疵导入", businessType = BusinessType.OTHER)
    @PostMapping("/submitflaw")
    public AjaxResult submitFlaw(@RequestBody Map<String, Object> param) {
        List<String> idList = (List<String>) param.get("ids");
        List<Map<String, Object>> excludedRows = (List<Map<String, Object>>) param.get("excludedRows");

        // 查询所有 document_number
        List<String> documentNumbers = new ArrayList<>();
        for (String id : idList) {
            FlawpendingInput input = flawpendingInputService.getById(id);
            documentNumbers.add(input.getDocumentNumber());
        }

        if (documentNumbers.isEmpty()) {
            return AjaxResult.error("未找到有效的 document_number");
        }

        // 去重
        List<String> uniqueDocumentNumbers = documentNumbers.stream().distinct().toList();

        // 使用 MyBatis Plus 查询完整数据集
        LambdaQueryWrapper<FlawpendingInput> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(FlawpendingInput::getDocumentNumber, uniqueDocumentNumbers);

        List<FlawpendingInput> list = flawpendingInputService.list(wrapper);
        if (list == null || list.isEmpty()) {
            return AjaxResult.error("未找到与 document_number 匹配的数据");
        }

        // 如果有需要排除的记录，则从列表中移除
        if (excludedRows != null && !excludedRows.isEmpty()) {
            // 创建排除记录的标识集合
            Set<String> excludedKeys = new HashSet<>();
            for (Map<String, Object> excludedRow : excludedRows) {
                String documentNumber = (String) excludedRow.get("documentNumber");
                String currentNodeId = (String) excludedRow.get("currentNodeId");
                if (documentNumber != null && currentNodeId != null) {
                    excludedKeys.add(documentNumber + "_" + currentNodeId);
                }
            }

            // 从列表中移除被排除的记录
            list.removeIf(input -> excludedKeys.contains(input.getDocumentNumber() + "_" + input.getCurrentNodeId()));
        }

        if (list.isEmpty()) {
            return AjaxResult.error("所有记录都已被排除，没有需要提交的数据");
        }

        boolean result = flawpendingInputService.submitFlaw(list);
        return toAjax(result ? 1 : 0);
    }

    @ApiOperation("提交瑕疵数据进入流程(新)")
    @Log(title = "瑕疵导入", businessType = BusinessType.OTHER)
    @PostMapping("/submitflawNew")
    public AjaxResult submitFlawNew(@RequestBody Map<String, Object> param) {
        List<String> idList = (List<String>) param.get("ids");
        List<Map<String, Object>> excludedRows = (List<Map<String, Object>>) param.get("excludedRows");

        // 查询所有 document_number
        List<String> documentNumbers = new ArrayList<>();
        for (String id : idList) {
            FlawpendingInput input = flawpendingInputService.getById(id);
            documentNumbers.add(input.getDocumentNumber());
        }

        if (documentNumbers.isEmpty()) {
            return AjaxResult.error("未找到有效的 document_number");
        }

        // 去重
        List<String> uniqueDocumentNumbers = documentNumbers.stream().distinct().toList();

        // 使用 MyBatis Plus 查询完整数据集
        LambdaQueryWrapper<FlawpendingInput> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(FlawpendingInput::getDocumentNumber, uniqueDocumentNumbers);

        List<FlawpendingInput> list = flawpendingInputService.list(wrapper);
        if (list == null || list.isEmpty()) {
            return AjaxResult.error("未找到与 document_number 匹配的数据");
        }

        // 如果有需要排除的记录，则从列表中移除
        if (excludedRows != null && !excludedRows.isEmpty()) {
            // 创建排除记录的标识集合
            Set<String> excludedKeys = new HashSet<>();
            for (Map<String, Object> excludedRow : excludedRows) {
                String documentNumber = (String) excludedRow.get("documentNumber");
                String currentNodeId = (String) excludedRow.get("currentNodeId");
                if (documentNumber != null && currentNodeId != null) {
                    excludedKeys.add(documentNumber + "_" + currentNodeId);
                }
            }

            // 从列表中移除被排除的记录
            list.removeIf(input -> excludedKeys.contains(input.getDocumentNumber() + "_" + input.getCurrentNodeId()));
        }

        if (list.isEmpty()) {
            return AjaxResult.error("所有记录都已被排除，没有需要提交的数据");
        }

        logger.info("提交瑕疵数据进入流程,数据:{}", list);
        boolean result = flawpendingInputService.submitFlawNew(list);
        return toAjax(result ? 1 : 0);
    }

    @ApiOperation("验证瑕疵导入数据")
    @PostMapping("/validate")
    public AjaxResult validateFlawpendingInputData(@RequestBody List<FlawpendingInput> dataList) {
        try {
            flawpendingInputService.validateFlawpendingInputData(dataList);
            return AjaxResult.success("验证通过");
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }


    @ApiOperation("检查是否存在已完结/未完结的瑕疵")
    @PostMapping("/checkFinishedFlaw")
    public AjaxResult checkFinishedFlaw(@RequestBody FlawpendingInput flawpendingInput) {
        try {
            String documentNumber = flawpendingInput.getDocumentNumber();
            String currentNodeId = flawpendingInput.getCurrentNodeId();
            String flawPushTimes = flawpendingInput.getFlawPushTimes();

            if (StringUtils.isBlank(documentNumber) || StringUtils.isBlank(currentNodeId)) {
                return AjaxResult.error("业务单据号和当前节点ID不能为空");
            }

            boolean exists = flawpendingInputService.checkFinishedFlaw(documentNumber, currentNodeId,flawPushTimes);

            Map<String, Object> result = new HashMap<>();
            result.put("exists", exists);
            return AjaxResult.success(result);
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("检查失败: " + e.getMessage());
        }
    }
}
