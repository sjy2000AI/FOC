package cn.wilmar.mdm.controller;

import cn.wilmar.mdm.domain.UploadCompanyPermission;
import cn.wilmar.mdm.domain.dto.CompanyPermissionTemplateDto;
import cn.wilmar.mdm.domain.dto.PermissionAddRequest;
import cn.wilmar.mdm.service.IUploadCompanyPermissionMgtService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 利润目标达成上传-公司代码权限维护（供配置页/管理员使用）
 */
@Api(tags = "利润目标达成-上传公司权限维护")
@RestController
@RequestMapping("/profitTargetUpload/permission")
public class UploadCompanyPermissionController extends BaseController {

    private final IUploadCompanyPermissionMgtService permissionMgtService;

    public UploadCompanyPermissionController(IUploadCompanyPermissionMgtService permissionMgtService) {
        this.permissionMgtService = permissionMgtService;
    }

    @ApiOperation("按用户查询可上传的公司代码列表")
    @GetMapping("/list")
    public R<List<UploadCompanyPermission>> list(
            @ApiParam(value = "用户名（域账号）", required = true) @RequestParam String username) {
        return R.ok(permissionMgtService.listByUsername(username));
    }

    @ApiOperation("新增用户公司代码权限")
    @PostMapping("/add")
    public R<Integer> add(@Valid @RequestBody PermissionAddRequest request) {
        int n = permissionMgtService.add(
                request.getUsername(),
                request.getCompanyCode(),
                request.getRemark());
        return R.ok(n);
    }

    @ApiOperation("删除用户公司代码权限")
    @DeleteMapping("/delete")
    public R<Integer> delete(
            @RequestParam String username,
            @RequestParam String companyCode) {
        int n = permissionMgtService.deleteByUsernameAndCompanyCode(username, companyCode);
        return R.ok(n);
    }

    @ApiOperation("导出上传公司代码权限导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        EasyExcelUtil<CompanyPermissionTemplateDto> util = new EasyExcelUtil<>(CompanyPermissionTemplateDto.class);
        util.importTemplateEasyExcel(response, "上传公司代码权限");
    }

    @ApiOperation("按模板导入上传公司代码权限")
    @PostMapping("/import")
    public R<Integer> importData(
            @ApiParam(value = "Excel 文件（与模板列一致：用户名、公司代码）", required = true)
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return R.fail("请选择上传文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            return R.fail("仅支持 .xlsx 文件");
        }
        EasyExcelUtil<CompanyPermissionTemplateDto> util = new EasyExcelUtil<>(CompanyPermissionTemplateDto.class);
        List<CompanyPermissionTemplateDto> rows = util.importEasyExcel(file.getInputStream());
        int count = permissionMgtService.batchImport(rows);
        return R.ok(count, "导入成功，新增 " + count + " 条权限。");
    }
}
