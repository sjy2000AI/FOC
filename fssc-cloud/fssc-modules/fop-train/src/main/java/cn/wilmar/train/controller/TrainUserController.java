package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainUser;
import cn.wilmar.train.service.ITrainUserService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 人员管理Controller
 *
 * @author shijunyi
 * @date 2023-12-28
 */
@RestController
@RequestMapping("/TrainUser")
public class TrainUserController extends BaseController
{
    @Autowired
    private ITrainUserService trainUserService;

    @PostMapping("addUsers")
    public AjaxResult addUsers(@RequestBody List<TrainUser> trainUser) {
        return toAjax(trainUserService.addUsers(trainUser));
    }

    /**
     * 查询人员管理列表
     */
    @RequiresPermissions("train:TrainUser:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainUser trainUser)
    {
        startPage();
        List<TrainUser> list = trainUserService.selectTrainUserList(trainUser);
        return getDataTable(list);
    }

    /**
     * 导出人员管理列表
     */
    @RequiresPermissions("train:TrainUser:export")
    @FopLog(title = "人员管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainUser trainUser)
    {
        List<TrainUser> list = trainUserService.selectTrainUserList(trainUser);
        ExcelUtil<TrainUser> util = new ExcelUtil<TrainUser>(TrainUser.class);
        util.exportExcel(response, list, "人员管理数据");
    }

    /**
     * 获取人员管理详细信息
     */
    @RequiresPermissions("train:TrainUser:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trainUserService.selectTrainUserById(id));
    }

    /**
     * 新增人员管理
     */
    @RequiresPermissions("train:TrainUser:add")
    @FopLog(title = "人员管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainUser trainUser)
    {
        return toAjax(trainUserService.insertTrainUser(trainUser));
    }

    /**
     * 修改人员管理
     */
    @RequiresPermissions("train:TrainUser:edit")
    @FopLog(title = "人员管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainUser trainUser)
    {
        return toAjax(trainUserService.updateTrainUser(trainUser));
    }

    /**
     * 删除人员管理
     */
    @RequiresPermissions("train:TrainUser:remove")
    @FopLog(title = "人员管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trainUserService.deleteTrainUserByIds(ids));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainUser> util = new ExcelUtil<>(TrainUser.class);
        util.importTemplateExcel(response, "人员管理数据模板");
    }

    /**
     * 导入人员管理
     */
    @FopLog(title = "人员管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:TrainUser:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainUser> util = new ExcelUtil<>(TrainUser.class);
        List<TrainUser> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainUserService.importTrainUser(dataList, updateSupport, operName);
        return success(message);
    }
}
