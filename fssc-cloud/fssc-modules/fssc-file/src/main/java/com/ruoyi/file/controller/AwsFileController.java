package com.ruoyi.file.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileTypeUtil;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.file.api.domain.SysFile;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.file.constant.FileConstants;
import com.ruoyi.file.domain.FileInfo;
import com.ruoyi.file.service.IAwsFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.net.ssl.SSLContext;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AWS文件管理的controller
 * @date 2024/1/9 14:16
 */
@Slf4j
@RestController
@Api(tags = "AWS-S3文件管理")
@RequestMapping("/aws-s3")
public class AwsFileController {

    private static final String HTTP_STR = "http";
    private final IAwsFileService awsFileService;
    @Value("${amazon.s3.localUrl}")
    private String localUrl;
    @Value("${amazon.s3.focLocalUrl}")
    private String focLocalUrl;

    @Autowired
    public AwsFileController(IAwsFileService awsFileService) {
        this.awsFileService = awsFileService;
    }

    /**
     * foc上传头像
     *
     * @param file 上传的文件对象
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.api.fop.work.domain.SysFile>
     * @author: zhanliangliang
     * @time: 2024/7/12 13:45
     */
    @ApiOperation(value = "头像上传")
    @PostMapping("/uploadImg")
    public R<SysFile> uploadFile(@ApiParam(value = "上传的文件参数file")
                                 @RequestPart(value = "file") MultipartFile file) {
        if (null == file) {
            return R.fail("上传的文件为空！");
        }

        try {
            SysFile sysFile = new SysFile();
            FileInfo fileInfo = awsFileService.uploadFile(file);
            String fileKey = fileInfo.getFileKey();
            String fileUrl = focLocalUrl.concat(FileConstants.FILE_URL_PARAM_SUFFIX).concat(fileKey);
            sysFile.setUrl(fileUrl);
            sysFile.setFileKey(fileKey);
            String fileName = fileInfo.getFileName();
            sysFile.setName(fileName);
            return R.ok(sysFile);
        } catch (Exception e) {
            return R.fail("文件上传失败, 请联系系统管理员！");
        }
    }

    @ApiOperation(value = "文件上传")
    @PostMapping("/upload")
    public R<List<FileInfo>> uploadFiles(@ApiParam(value = "上传的文件参数file")
                                         @RequestPart(value = "file") MultipartFile[] files) {
        if (null == files) {
            return R.fail("上传的文件为空！");
        }
        try {
            List<FileInfo> fileInfoList = awsFileService.uploadFile(files);
            fileInfoList.forEach(f -> {
                String fileUrl = localUrl.concat(FileConstants.FILE_URL_PARAM_SUFFIX).concat(f.getFileKey());
                f.setFileUrl(fileUrl);
            });
            return R.ok(fileInfoList);
        } catch (Exception e) {
            return R.fail("文件上传失败！" + e.getMessage());
        }
    }

    @ApiOperation(value = "FOC文件上传")
    @PostMapping("/foc-upload")
    public R<List<FileInfo>> uploadFocFiles(@ApiParam(value = "上传的文件参数file")
                                            @RequestPart(value = "file") MultipartFile[] files) {
        if (null == files) {
            return R.fail("上传的文件为空！");
        }
        try {
            List<FileInfo> fileInfoList = awsFileService.uploadFile(files);
            fileInfoList.forEach(f -> {
                String fileUrl = focLocalUrl.concat(FileConstants.FILE_URL_PARAM_SUFFIX).concat(f.getFileKey());
                f.setFileUrl(fileUrl);
            });
            return R.ok(fileInfoList);
        } catch (Exception e) {
            return R.fail("文件上传失败, 请联系系统管理员！");
        }
    }

    @ApiOperation(value = "文件下载，文件名前端需要使用decodeURI(fileName) 解密")
    @PostMapping("/download")
    public void downloadFile(HttpServletResponse response,
                             @RequestBody FileInfo fileInfo) throws Exception {
        awsFileService.downloadFile(response, fileInfo);
    }

    @ApiOperation(value = "批量删除多个文件")
    @DeleteMapping
    public R<Void> deleteFiles(@RequestBody List<FileInfo> fileInfoList) throws Exception {
        if (CollectionUtils.isEmpty(fileInfoList)) {
            return R.fail("要删除的对象不能为空！");
        }
        awsFileService.deleteFiles(fileInfoList);
        return R.ok();
    }

    @ApiOperation(value = "获取S3上的文件URL")
    @GetMapping("/preview")
    public void getFileUrl(HttpServletResponse response,
                           @RequestParam @ApiParam(value = "S3上的文件key") String fileKey) throws Exception {
        String url = awsFileService.getFileUrl(fileKey);
        if (StringUtils.isNotEmpty(url)) {
            response.sendRedirect(url);
        }
    }

    @ApiOperation(value = "foc文件预览")
    @GetMapping("/previews")
    public R<?> getFileUrls(
            @RequestParam @ApiParam(value = "S3上的文件key") String fileKey) throws Exception {
        String url = awsFileService.getFileUrl(fileKey);
        return R.ok(url);
    }

    @ApiOperation(value = "获取cvm AWS S3上的文件URL")
    @GetMapping("/url/cvm")
    public R<FileInfoVO> getCvmFileUrl(@RequestParam("fileKey") @ApiParam(value = "S3上的文件key") String fileKey) throws Exception {
        try {
            String url;
            if (StringUtils.isNotEmpty(fileKey) && fileKey.startsWith(HTTP_STR)) {
                url = fileKey;
                String pdfContentType = awsFileService.getFileTypeByMagicNumber(fileKey);
                if (!"application/pdf".equals(pdfContentType)) {
                    return R.ok(new FileInfoVO(url, url, "jpg"));
                } else {
                    String urlToBase64 = awsFileService.downloadS3PdfToBase64(fileKey);
                    return R.ok(new FileInfoVO(urlToBase64, url, "pdf"));
                }
            } else {
                url = awsFileService.getCvmFileUrl(fileKey);
                String fileType = awsFileService.getFileTypeByMagicNumber(fileKey);
                if ("application/pdf".equals(fileType)) {
                    log.info("pdf");
                    return R.ok(new FileInfoVO(awsFileService.downloadS3PdfToBase64(fileKey), url, fileType));
                } else {
                    log.info("不走pdf");
                    return R.ok(new FileInfoVO(url, url, fileType));
                }
            }
        } catch (Exception e) {
            log.info("报错");
            return R.ok(new FileInfoVO(fileKey, "url", "未知"));
        }

    }

    @ApiOperation(value = "根据文件fileKey获取访问地址")
    @PostMapping("/file-url")
    public R<Map<String, String>> getFileUrlByFileKeys(@ApiParam(value = "上传的文件fileKey清单")
                                                       @RequestBody List<String> fileKeys) {
        if (CollUtil.isEmpty(fileKeys)) {
            return R.fail("上传的文件fileKey清单！");
        }

        return R.ok(fileKeys.stream().collect(Collectors.toMap(
                fileKey -> fileKey,
                fileKey -> localUrl.concat(FileConstants.FILE_URL_PARAM_SUFFIX).concat(URLEncoder.encode(fileKey, StandardCharsets.UTF_8)),
                (oldValue, newValue) -> newValue
        )));
    }

    @ApiOperation(value = "下载附件")
    @PostMapping("/download-file")
    public R<byte[]> downloadFile(@RequestBody FileFormInfo fileInfo) throws Exception {
        return R.ok(awsFileService.downloadFile(fileInfo));
    }

}
