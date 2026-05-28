package cn.wilmar.system.controller;

import cn.wilmar.system.domain.Demand;
import cn.wilmar.system.service.IDemandService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

import static com.ruoyi.common.security.utils.SecurityUtils.getLoginUser;

/**
 * rpa业务需求平台Controller
 * 
 * @author shijunyi
 * @date 2023-10-20
 */
@RestController
@RequestMapping("/demand")
public class DemandController extends BaseController
{
    @Autowired
    private IDemandService demandService;


    /**
     * 查询rpa业务需求平台列表
     */
    @RequiresPermissions("system:demand:list")
    @GetMapping("/list")
    public TableDataInfo list(Demand demand)
    {
        startPage();
        List<Demand> list = demandService.selectDemandList(demand);
        return getDataTable(list);
    }

    /**
     * 导出rpa业务需求平台列表
     */
    @RequiresPermissions("system:demand:export")
    @Log(title = "rpa业务需求平台", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Demand demand)
    {
        List<Demand> list = demandService.selectDemandList(demand);
        ExcelUtil<Demand> util = new ExcelUtil<Demand>(Demand.class);
        util.exportExcel(response, list, "rpa业务需求平台数据");
    }

    /**
     * 导入rpa清单列表
     */
    @Log(title = "rpa管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<Demand> util = new ExcelUtil<Demand>(Demand.class);
        List<Demand> demandList = util.importExcel(file.getInputStream());
        LoginUser loginUser = getLoginUser();
        String operName = loginUser.getUsername();
        String message = demandService.importDemand(demandList, updateSupport, operName);
        return AjaxResult.success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<Demand> util = new ExcelUtil<Demand>(Demand.class);
        util.importTemplateExcel(response, "rpa数据");
    }

    /**
     * 获取rpa业务需求平台详细信息
     */
    @RequiresPermissions("system:demand:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(demandService.selectDemandById(id));
    }

    /**
     * 新增rpa业务需求平台
     */
    @RequiresPermissions("system:demand:add")
    @Log(title = "rpa业务需求平台", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Demand demand)
    {
        return toAjax(demandService.insertDemand(demand));
    }

    /**
     * 修改rpa业务需求平台
     */
    @RequiresPermissions("system:demand:edit")
    @Log(title = "rpa业务需求平台", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Demand demand)
    {
        return toAjax(demandService.updateDemand(demand));
    }

    /**
     * 删除rpa业务需求平台
     */
    @RequiresPermissions("system:demand:remove")
    @Log(title = "rpa业务需求平台", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(demandService.deleteDemandByIds(ids));
    }
}
