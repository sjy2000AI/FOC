package com.ruoyi.file.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.ip.IpUtils;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.file.constant.FileConstants;
import com.ruoyi.file.domain.vo.FileFormInfoVO;
import com.ruoyi.file.service.IFileFormInfoService;
import com.ruoyi.file.service.IFssc2Service;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单附件的操作的控制类
 * @date 2024/3/25 16:50
 */
@Api(tags = "表单附件的操作")
@RestController
@RequestMapping("/form")
public class FormFileController {

    private final IFileFormInfoService fileFormInfoService;
    @Value("${amazon.s3.localUrl}")
    private String localUrl;

    private final IFssc2Service fssc2Service;

    @Autowired
    public FormFileController(IFileFormInfoService fileFormInfoService,
                              IFssc2Service fssc2Service) {
        this.fileFormInfoService = fileFormInfoService;
        this.fssc2Service = fssc2Service;
    }

    @ApiOperation(value = "根据业务单号查询附件")
    @GetMapping("/list/{businessId}")
    public R<List<FileFormInfo>> getByBusinessId(@ApiParam(value = "业务单号") @PathVariable("businessId") String businessId) {
        return R.ok(fileFormInfoService.listByBusinessId(businessId));
    }

    @ApiOperation(value = "根据业务单号模糊查询附件")
    @GetMapping("/list/fuzzy/{businessId}")
    public R<List<FileFormInfo>> fuzzySearchByBizId(@ApiParam(value = "业务单号") @PathVariable("businessId") String businessId) {
        return R.ok(fileFormInfoService.fuzzySearchByBizId(businessId));
    }

    @ApiOperation(value = "根据查询条件查询附件")
    @PostMapping("/list")
    public R<List<FileFormInfo>> getByCondition(@ApiParam(value = "查询条件VO") @Validated @RequestBody FileFormInfoVO fileFormInfoVO) {
        List<FileFormInfo> fileList = fileFormInfoService.listByCondition(fileFormInfoVO);
        if (CollUtil.isNotEmpty(fileList)) {
            fileList.forEach(item -> {
                item.setFileUrl(localUrl.concat(FileConstants.FILE_URL_PARAM_SUFFIX).concat(URLEncoder.encode(item.getFileKey(), StandardCharsets.UTF_8)));
            });
        }
        return R.ok(fileList);
    }

    @ApiOperation(value = "批量新增附件信息")
    @PostMapping("/save")
    public R<Boolean> saveFile(@Validated @RequestBody ValidateList<FileFormInfo> fileFormInfoList) {
        fileFormInfoList.forEach(s -> s.setIpAddress(IpUtils.getIpAddr()));
        return R.ok(fileFormInfoService.saveBatch(fileFormInfoList));
    }

    @ApiOperation(value = "根据id批量物理删除附件，只能删除自己上传的附件")
    @DeleteMapping()
    @Log(title = "物理删除附件", businessType = BusinessType.DELETE)
    public R<Void> deleteFile(@RequestBody Long[] ids) {
        List<FileFormInfo> list = fileFormInfoService.listByIds(Arrays.stream(ids).toList());
        if (CollUtil.isNotEmpty(list)) {
            //获取当前登录用户
            String userName = SecurityContextHolder.getUserName();
            //找到不是自己上传的附件
            List<FileFormInfo> illegalList = list.stream().filter(f -> !f.getCreateBy().equalsIgnoreCase(userName)).toList();
            if (CollUtil.isNotEmpty(illegalList)) {
                return R.fail("只能删除自己上传的附件！");
            }
        }
        boolean result = fileFormInfoService.deleteByIds(ids);
        if (!result) {
            return R.fail("附件删除失败！");
        }
        return R.ok();
    }

    @ApiOperation(value = "根据id批量逻辑删除附件，只能删除自己上传的附件")
    @PostMapping()
    @Log(title = "逻辑删除附件", businessType = BusinessType.DELETE)
    public R<Void> deleteFileLogical(@RequestBody Long[] ids) {
        List<FileFormInfo> list = fileFormInfoService.listByIds(Arrays.stream(ids).toList());
        if (CollUtil.isNotEmpty(list)) {
            //获取当前登录用户
            String userName = SecurityContextHolder.getUserName();
            //找到不是自己上传的附件
            List<FileFormInfo> illegalList = list.stream().filter(f -> !f.getCreateBy().equalsIgnoreCase(userName)).toList();
            if (CollUtil.isNotEmpty(illegalList)) {
                return R.fail("只能删除自己上传的附件！");
            }
        }
        boolean result = fileFormInfoService.deleteByIdsLogical(ids);
        if (!result) {
            return R.fail("附件删除失败！");
        }
        return R.ok();
    }

    @ApiOperation(value = "查询单据的附件数量")
    @GetMapping("/count/{businessId}")
    public R<Long> countFile(@ApiParam(value = "单据号") @PathVariable("businessId") String businessId) {
        return R.ok(fileFormInfoService.countFile(businessId));
    }

    @ApiOperation(value = "根据id批量物理删除附件，不限制只能删除自己上传的附件")
    @DeleteMapping("/noIdentity")
    @InnerAuth
    @Log(title = "物理删除附件(无认证)", businessType = BusinessType.DELETE)
    public R<Void> deleteFileNoIdentity(@RequestBody Long[] ids) {
        List<FileFormInfo> list = fileFormInfoService.listByIds(Arrays.stream(ids).toList());
        if (CollUtil.isNotEmpty(list)) {
            boolean result = fileFormInfoService.deleteByIds(ids);
            if (!result) {
                return R.fail("附件删除失败！");
            }
        } else {
            return R.fail("删除的数据不能为空！");
        }
        return R.ok();
    }


    /**
     * @MethodName: queryFssc2SharePointUrl
     * @Description: 查询FSSC2 SharePoint链接
     * @Author: yangmingrui
     * @Date: 2025/4/28 21:33
     * @param: businessId
     * @param: fromUrl
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "查询FSSC2 SharePoint链接", notes = "查询FSSC2 SharePoint链接", httpMethod = "GET")
    @GetMapping("/fssc2/sharepoint/{businessId}")
    public R queryFssc2SharePointUrl(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                     @PathVariable("businessId") String businessId,
                                     @RequestParam(name = "fromUrl", required = false) String fromUrl){
        String url = fssc2Service.queryFssc2SharePointUrl(businessId, fromUrl);
        if(StringUtils.isNotEmpty(url)){
            return R.ok(url);
        }
        return R.fail("未获取到文件链接地址！");
    }

    @ApiOperation(value = "根据业务单号查询行项目附件", httpMethod = "GET")
    @GetMapping("/itemFileList/{businessId}")
    public R<List<FileFormInfo>> getItemFileList(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                     @PathVariable("businessId") String businessId) {
        return R.ok(fileFormInfoService.getItemFileList(businessId));
    }
}
