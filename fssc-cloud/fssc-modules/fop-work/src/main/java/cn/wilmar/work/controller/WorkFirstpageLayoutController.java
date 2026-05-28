package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.WorkFirstpageLayout;
import cn.wilmar.work.service.IWorkFirstpageLayoutService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 首页个人配置Controller
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@Api("首页个人配置")
@RestController
@RequestMapping("/firstpageLayout")
public class WorkFirstpageLayoutController extends BaseController
{
    @Autowired
    private IWorkFirstpageLayoutService workFirstpageLayoutService;

    @ApiOperation("保存用户首页布局配置")
    @PostMapping("/save")
    public AjaxResult saveUserLayout(@RequestBody WorkFirstpageLayout workFirstpageLayout)
    {
        try {
            boolean result = workFirstpageLayoutService.saveUserLayout(workFirstpageLayout);
            return result ? success("保存成功") : error("保存失败");
        } catch (Exception e) {
            return error("保存失败：" + e.getMessage());
        }
    }

    @ApiOperation("获取用户首页布局配置")
    @GetMapping("/getByUserCode")
    public AjaxResult getByUserCode(@RequestParam("userCode") String userCode)
    {
        WorkFirstpageLayout layout = workFirstpageLayoutService.selectByUserCode(userCode);
        return success(layout);
    }
}
