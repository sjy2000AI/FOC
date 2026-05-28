package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.EpmpendingEpmInfo;
import cn.wilmar.work.mapper.EpmpendingContractInfoMapper;
import cn.wilmar.work.mapper.EpmpendingEpmFileMapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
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
import cn.wilmar.work.domain.EpmpendingContractInfo;
import cn.wilmar.work.service.IEpmpendingContractInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * epm传送合同Controller
 * 
 * @author lujunda
 * @date 2025-01-24
 */
@Api("epm传送合同")
@RestController
@RequestMapping("/EpmpendingContractInfo")
public class EpmpendingContractInfoController extends BaseController
{
    @Autowired
    private IEpmpendingContractInfoService epmpendingContractInfoService;

    @Autowired
    private EpmpendingContractInfoMapper epmpendingContractInfoMapper;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:EpmpendingContractInfo:list")
    @GetMapping("/list")
    public TableDataInfo list(EpmpendingContractInfo epmpendingContractInfo)
    {
        startPage();
        List<EpmpendingContractInfo> list = epmpendingContractInfoService.selectEpmpendingContractInfoList(epmpendingContractInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:EpmpendingContractInfo:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(epmpendingContractInfoService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:EpmpendingContractInfo:export")
    @Log(title = "epm传送合同", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EpmpendingContractInfo epmpendingContractInfo)
    {
        List<EpmpendingContractInfo> list = epmpendingContractInfoService.selectEpmpendingContractInfoList(epmpendingContractInfo);
        ExcelUtil<EpmpendingContractInfo> util = new ExcelUtil<EpmpendingContractInfo>(EpmpendingContractInfo.class);
        util.exportExcel(response, list, "epm传送合同数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:EpmpendingContractInfo:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(epmpendingContractInfoService.selectEpmpendingContractInfoById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:EpmpendingContractInfo:add")
    @Log(title = "epm传送合同", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EpmpendingContractInfo epmpendingContractInfo)
    {
        return toAjax(epmpendingContractInfoService.saveOrUpdate(epmpendingContractInfo));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:EpmpendingContractInfo:edit")
    @Log(title = "epm传送合同", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EpmpendingContractInfo epmpendingContractInfo)
    {
        try{
            boolean b = epmpendingContractInfoService.updateById(epmpendingContractInfo);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:EpmpendingContractInfo:remove")
    @Log(title = "epm传送合同", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingContractInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EpmpendingContractInfo> util = new ExcelUtil<>(EpmpendingContractInfo.class);
        util.importTemplateExcel(response, "epm传送合同数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "epm传送合同", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:EpmpendingContractInfo:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EpmpendingContractInfo> util = new ExcelUtil<>(EpmpendingContractInfo.class);
        List<EpmpendingContractInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = epmpendingContractInfoService.importEpmpendingContractInfo(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("获取epm合同下载链接")
    @GetMapping("/foc/{documentNumber}/{pushTimes}")
    public R getFocContractFileByDocumentNumber(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
        List<EpmpendingContractInfo> list =  epmpendingContractInfoService.getFiles(documentNumber,pushTimes);
        return R.ok(list);
    }

    @ApiOperation("获取epm下载数量")
    @GetMapping("/number/{documentNumber}/{pushTimes}")
    public R getUrlNumber(@PathVariable("documentNumber") String documentNumber,@PathVariable("pushTimes") Integer pushTimes){
        int result = epmpendingContractInfoMapper.checkName(documentNumber,pushTimes);
        return  R.ok(result);
    }
}
