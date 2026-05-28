package cn.wilmar.train.controller;

import cn.wilmar.train.domain.Certificate;
import cn.wilmar.train.domain.Certificates;
import cn.wilmar.train.domain.CertificateStats;
import cn.wilmar.train.service.ICertificateService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 岗位资质Controller
 *
 * @author kongjie
 * @date 2023-11-17
 */
@RestController
@RequestMapping("/certificate")
public class CertificateController extends BaseController
{
    @Autowired
    private ICertificateService certificateService;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;
    /**
     * 查询岗位资质列表(成绩）
     */
    @RequiresPermissions("train:certificate:list")
    @GetMapping("/list")
    public TableDataInfo list(Certificate certificate)
    {
        startPage();
        List<Certificate> list = certificateService.selectCertificateList(certificate);
        return getDataTable(list);
    }

    /**
     * 页面顶部数字卡片统计
     */
    @RequiresPermissions("train:certificate:list")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        CertificateStats stats = certificateService.getCertificateStats();
        return success(stats);
    }

    /**
     * 查询考试记录列表
     */
    @RequiresPermissions("train:certificate:new")
    @GetMapping("/new")
    public TableDataInfo listNew(Certificate certificate)
    {
        startPage();
        List<Certificate> list = certificateService.selectCertificateListNew(certificate);
        return getDataTable(list);
    }
    /**
     * 导出岗位资质列表
     */
    @RequiresPermissions("train:certificate:export")
    @FopLog(title = "岗位资质", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Certificate certificate)
    {
        List<Certificate> list = certificateService.selectCertificateListNew(certificate);
        ExcelUtil<Certificate> util = new ExcelUtil<Certificate>(Certificate.class);
        util.exportExcel(response, list, "岗位资质数据");
    }
    /**
     * 导出岗位资质列表1
     */
    @RequiresPermissions("train:certificate:exports")
    @FopLog(title = "岗位资质", businessType = BusinessType.EXPORT)
    @PostMapping("/exports")
    public void exports(HttpServletResponse response, Certificates certificate)
    {
        List<Certificates> list = certificateService.selectCertificateLists(certificate);
        ExcelUtil<Certificates> util = new ExcelUtil<Certificates>(Certificates.class);
        util.exportExcel(response, list, "岗位资质数据");
    }

    /**
     * 获取岗位资质详细信息
     */
    @RequiresPermissions("train:certificate:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(certificateService.selectCertificateById(id));
    }

    /**
     * 新增岗位资质
     */
    @RequiresPermissions("train:certificate:add")
    @FopLog(title = "岗位资质", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Certificate certificate)
    {
        return toAjax(certificateService.insertCertificate(certificate));
    }

    /**
     * 修改岗位资质
     */
    @RequiresPermissions("train:certificate:editNew")
    @FopLog(title = "岗位资质", businessType = BusinessType.UPDATE)
    @PutMapping("/editNew")
    public AjaxResult editNew(@RequestBody Certificate certificate)
    {
        return toAjax(certificateService.updateCertificateNew(certificate));
    }

    /**
     * 修改岗位资质
     */
    @RequiresPermissions("train:certificate:edit")
    @FopLog(title = "岗位资质", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Certificate certificate)
    {
        return toAjax(certificateService.updateCertificate(certificate));
    }



    /**
     * 删除岗位资质
     */
    @RequiresPermissions("train:certificate:remove")
    @FopLog(title = "岗位资质", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(certificateService.deleteCertificateByIds(ids));
    }


    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Certificate> util = new ExcelUtil<>(Certificate.class);
        util.importTemplateExcel(response, "岗位资质数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "岗位资质", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:certificate:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Certificate> util = new ExcelUtil<>(Certificate.class);
        List<Certificate> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = certificateService.importCertificate(dataList, updateSupport, operName);
        return success(message);
    }

//    @RequiresPermissions("train:certificate:sendData")
    @FopLog(title = "发送过期数据",businessType = BusinessType.OTHER)
    @PutMapping("/sendDatas/{item}")
    public AjaxResult sendDatas(@PathVariable("item") String item) {
        int i = certificateService.sendDatas(item);
        if (i > 0) {
            return success("数据成功发送");
        }
        return error("错误：本月数据均已发送，无需重复发送");
    }

    @GetMapping("updateDataList")
    @RequiresPermissions("train:certificate:updateDataList")
    public AjaxResult updateDataList() {
        certificateService.updateDataList();
        return success("计算完成");
    }

    @GetMapping("editPeople")
    @RequiresPermissions("train:certificate:editPeople")
    public AjaxResult editPeople()
    {
        List<Certificate> certificateList =certificateService.getAll();
        for(Certificate certificate1 : certificateList){
            R<FopSysUser> wuxSysUser =remoteFopSystemService.findByNickNameDe(certificate1.getUserName(), SecurityConstants.INNER);
            if ("2".equals(wuxSysUser.getData().getDelFlag()) || "1".equals(wuxSysUser.getData().getStatus())) {
                certificate1.setIsPeopleDeleted("2");
            }
            certificateService.updateCertificate(certificate1);
        }
        return success("更新完成");
    }
}
