package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.mapper.PositionUserMapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.PositionUser;
import cn.wilmar.work.service.IPositionUserService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 支付安全用户Controller
 * 
 * @author kongjie
 * @date 2025-05-19
 */
@Api("支付安全用户")
@RestController
@RequestMapping("/cfcaUser")
public class PositionUserController extends BaseController
{
    @Autowired
    private IPositionUserService positionUserService;

    @Autowired
    private PositionUserMapper positionUserMapper;


    @ApiOperation("查询列表")
    @RequiresPermissions("work:cfcaUser:list")
    @GetMapping("/list")
    public TableDataInfo list(PositionUser positionUser)
    {
        startPage();
        List<PositionUser> list = positionUserService.selectPositionUserList(positionUser);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:cfcaUser:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(positionUserService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:cfcaUser:export")
    @Log(title = "支付安全用户", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PositionUser positionUser)
    {
        List<PositionUser> list = positionUserService.selectPositionUserList(positionUser);
        ExcelUtil<PositionUser> util = new ExcelUtil<PositionUser>(PositionUser.class);
        util.exportExcel(response, list, "支付安全用户数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:cfcaUser:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(positionUserService.selectPositionUserById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:cfcaUser:add")
    @Log(title = "支付安全用户", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PositionUser positionUser)
    {
        return toAjax(positionUserService.saveOrUpdate(positionUser));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:cfcaUser:edit")
    @Log(title = "支付安全用户", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PositionUser positionUser)
    {
        try{
            boolean b = positionUserService.updateById(positionUser);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:cfcaUser:remove")
    @Log(title = "支付安全用户", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(positionUserService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PositionUser> util = new ExcelUtil<>(PositionUser.class);
        util.importTemplateExcel(response, "支付安全用户数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "支付安全用户", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:cfcaUser:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PositionUser> util = new ExcelUtil<>(PositionUser.class);
        List<PositionUser> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = positionUserService.importPositionUser(dataList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/getisCfca/{userCode}")
    public R<Integer> getisCfca(@PathVariable("userCode") String userCode) {
        Integer right;
        if (StringUtils.isNotEmpty(userCode)) {
            try {
                right = positionUserMapper.checkUserExists(userCode);
                // 拼接url并返回
                return R.ok(right);
            } catch (Exception e) {
                // 拼接url并返回
                return R.fail("查找失败");
            }
        } else {
            return R.fail("查找失败");
        }
    }



}
