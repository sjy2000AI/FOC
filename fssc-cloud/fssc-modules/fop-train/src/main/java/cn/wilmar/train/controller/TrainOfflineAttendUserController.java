package cn.wilmar.train.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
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
import cn.wilmar.train.domain.TrainOfflineAttendUser;
import cn.wilmar.train.service.ITrainOfflineAttendUserService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 培训签到信息Controller
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Api("培训签到信息")
@RestController
@RequestMapping("/attendUser")
public class TrainOfflineAttendUserController extends BaseController
{
    @Autowired
    private ITrainOfflineAttendUserService trainOfflineAttendUserService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineAttendUser trainOfflineAttendUser)
    {
        startPage();
        List<TrainOfflineAttendUser> list = trainOfflineAttendUserService.selectTrainOfflineAttendUserList(trainOfflineAttendUser);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOfflineAttendUserService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "培训签到信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineAttendUser trainOfflineAttendUser)
    {
        List<TrainOfflineAttendUser> list = trainOfflineAttendUserService.selectTrainOfflineAttendUserList(trainOfflineAttendUser);
        ExcelUtil<TrainOfflineAttendUser> util = new ExcelUtil<TrainOfflineAttendUser>(TrainOfflineAttendUser.class);
        util.exportExcel(response, list, "培训签到信息数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trainOfflineAttendUserService.selectTrainOfflineAttendUserById(id));
    }

    @ApiOperation("新增")
    @Log(title = "培训签到信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineAttendUser trainOfflineAttendUser)
    {
        return toAjax(trainOfflineAttendUserService.saveOrUpdate(trainOfflineAttendUser));
    }

    @ApiOperation("修改")
    @Log(title = "培训签到信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineAttendUser trainOfflineAttendUser)
    {
        try{
            boolean b = trainOfflineAttendUserService.updateById(trainOfflineAttendUser);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "培训签到信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trainOfflineAttendUserService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineAttendUser> util = new ExcelUtil<>(TrainOfflineAttendUser.class);
        util.importTemplateExcel(response, "培训签到信息数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "培训签到信息", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport, String relatedId ) throws Exception
    {
        ExcelUtil<TrainOfflineAttendUser> util = new ExcelUtil<>(TrainOfflineAttendUser.class);
        List<TrainOfflineAttendUser> dataList = util.importExcel(file.getInputStream(),1);
        String operName = FopSecurityUtils.getUsername();
        String message = trainOfflineAttendUserService.importTrainOfflineAttendUser(dataList, updateSupport, operName
                ,relatedId);
        return success(message);
    }
}
