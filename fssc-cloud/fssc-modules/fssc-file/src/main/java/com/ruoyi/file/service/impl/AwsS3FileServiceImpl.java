package com.ruoyi.file.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.alibaba.nacos.common.utils.IoUtils;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.file.MimeTypeUtils;
import com.ruoyi.file.domain.FileInfo;
import com.ruoyi.file.service.IAwsFileService;
import com.ruoyi.file.utils.FileUploadUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.ruoyi.common.security.utils.iam.DatatypeConverter.bytesToHex;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AWS S3文件存储服务
 * @date 2024/1/8 14:32
 */
@Slf4j
@Service
public class AwsS3FileServiceImpl implements IAwsFileService {

    @Value("${amazon.s3.bucket}")
    private String bucketName;

    @Value("${amazon.s3.cvmBucket}")
    private String cvmBucketName;

    @Resource
    AmazonS3 awsS3Client;

    @Override
    public FileInfo uploadFile(MultipartFile file) throws Exception {
        return uploadFileToS3(file);
    }

    @Override
    public List<FileInfo> uploadFile(MultipartFile[] files) throws Exception {
        if (ArrayUtil.isEmpty(files)) {
            return Collections.emptyList();
        }
        List<FileInfo> fileInfoList = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                fileInfoList.add(uploadFileToS3(file));
            }
        }
        return fileInfoList;
    }

    @Override
    public void downloadFile(HttpServletResponse response, FileInfo fileInfo) {
        S3ObjectInputStream inputStream = null;
        try {
            inputStream = getFileFromS3(fileInfo.getFileKey(), fileInfo.getFileName());
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String fileName = URLEncoder.encode(fileInfo.getFileName(), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ";filename*=UTF-8''" + fileName);
            IoUtils.copy(inputStream, response.getOutputStream());
        } catch (Exception e) {
            log.error("文件下载失败, 异常信息：{}", e.toString());
            throw new CustomException("文件下载失败！", e);
        } finally {
            IoUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 从AWS S3下载文件
     * @param fileInfo 下载的文件信息
     * @return: void
     * @author: zhouming
     * @date: 2025/4/15 9:54
     */
    @Override
    public byte[] downloadFile(FileFormInfo fileInfo) {
        S3ObjectInputStream s3ObjectInputStream = null;
        try {
            s3ObjectInputStream = getFileFromS3(fileInfo.getFileKey(), fileInfo.getFileName());
            return IOUtils.toByteArray(s3ObjectInputStream);
        } catch (Exception e) {
            log.error("文件下载失败, 异常信息：{}", e.toString());
            throw new CustomException("文件下载失败！", e);
        } finally {
            IoUtils.closeQuietly(s3ObjectInputStream);
        }
    }

    @Override
    public void deleteFile(FileInfo fileInfo) {
        //先判断文件是否存在，存在才删除
        boolean exist = awsS3Client.doesObjectExist(bucketName, fileInfo.getFileKey());
        if (!exist) {
            String errorMsg = StringUtils.format("文件[{}]不存在！", fileInfo.getFileName());
            log.error(errorMsg);
            throw new CustomException(errorMsg);
        }
        awsS3Client.deleteObject(bucketName, fileInfo.getFileKey());
    }

    @Override
    public void deleteFiles(List<FileInfo> fileInfoList) {
        List<DeleteObjectsRequest.KeyVersion> keyVersions = new ArrayList<>(fileInfoList.size());
        for (FileInfo fileInfo : fileInfoList) {
            keyVersions.add(new DeleteObjectsRequest.KeyVersion(fileInfo.getFileKey()));
        }
        awsS3Client.deleteObjects(new DeleteObjectsRequest(bucketName).withKeys(keyVersions));
    }

    @Override
    public String getFileUrl(String fileKey) {
        boolean exist = awsS3Client.doesObjectExist(bucketName, fileKey);
        if (!exist) {
            log.error("文件不存在！");
            throw new CustomException("文件不存在！");
        }
        GeneratePresignedUrlRequest urlRequest = new GeneratePresignedUrlRequest(bucketName, fileKey);
        URL url = awsS3Client.generatePresignedUrl(urlRequest);
        return url.toString();
    }

    /**
     * 获取cvm的s3路径
     *
     * @param fileKey AWS S3上文件的key
     * @return
     * @throws Exception
     */
    @Override
    public String getCvmFileUrl(String fileKey) {
        boolean exist = awsS3Client.doesObjectExist(cvmBucketName, fileKey);
        if (!exist) {
            log.error("文件不存在！");
            throw new CustomException("文件不存在！");
        }
        GeneratePresignedUrlRequest urlRequest = new GeneratePresignedUrlRequest(cvmBucketName, fileKey);
        URL url = awsS3Client.generatePresignedUrl(urlRequest);
        return url.toString();
    }

    @Override
    public String getFileTypeByMagicNumber(String fileKey) {
        // 入参校验
        if (StringUtils.isBlank(fileKey)) {
            log.error("getFileTypeByMagicNumber：fileKey不能为空");
            return "application/octet-stream";
        }

        S3ObjectInputStream inputStream = null;
        try {
            // 1. 从S3获取文件输入流（复用已有方法，自动校验文件是否存在）
            inputStream = getFileFromS3(fileKey, "magic_detect_temp");

            // 2. 读取文件前8字节（魔数最长不超过8字节，无需读取完整文件）
            byte[] magicBytes = new byte[8];
            int readLength = inputStream.read(magicBytes);

            // 3. 空文件处理
            if (readLength <= 0) {
                log.warn("getFileTypeByMagicNumber：文件为空，fileKey={}", fileKey);
                return "application/octet-stream";
            }

            // 4. 解析魔数，返回MIME类型
            return parseMagicNumber(magicBytes);

        } catch (CustomException | IOException e) {
            // 业务异常（如文件不存在，直接复用getFileFromS3的异常）
            log.error("getFileTypeByMagicNumber：业务异常，fileKey={}，msg={}", fileKey, e.getMessage());
            return "application/octet-stream";
        } catch (ServiceException e) {
            // IO异常（流读取失败、S3连接中断等）
            log.error("getFileTypeByMagicNumber：IO异常，fileKey={}", fileKey, e);
            return "application/octet-stream";
        } finally {
            // 关闭输入流，避免S3连接泄露（AWS SDK的IOUtils）
            IoUtils.closeQuietly(inputStream);
        }
    }

    @Override
    public String downloadS3PdfToBase64(String fileKey) {
        // 入参校验
        if (StringUtils.isBlank(fileKey)) {
            log.error("downloadS3PdfToBase64：fileKey不能为空");
            return null;
        }

        S3ObjectInputStream inputStream = null;
        ByteArrayOutputStream outputStream = null;
        try {
            // 1. 从S3获取PDF输入流（复用已有方法，自动校验文件是否存在）
            inputStream = getFileFromS3(fileKey, "pdf_to_base64_temp");

            // 2. 读取流内容到字节数组（流式处理，避免OOM）
            outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            byte[] pdfBytes = outputStream.toByteArray();

            // 3. 字节数组转Base64，拼接PDF前缀（前端可直接识别）
            String base64 = Base64.getEncoder().encodeToString(pdfBytes);
            String result = "data:application/pdf;base64," + base64;

            log.info("downloadS3PdfToBase64：转换成功，fileKey={}，Base64长度={}", fileKey, base64.length());
            return result;

        } catch (CustomException e) {
            // 业务异常（如文件不存在）
            log.error("downloadS3PdfToBase64：业务异常，fileKey={}，msg={}", fileKey, e.getMessage());
            return null;
        } catch (IOException e) {
            // IO异常（流读取失败、文件损坏等）
            log.error("downloadS3PdfToBase64：IO异常，fileKey={}", fileKey, e);
            return null;
        } finally {
            // 关闭流，释放资源
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(outputStream);
        }
    }

    private String parseMagicNumber(byte[] magicBytes) {
        // 转16进制（便于调试，实际判断用字节数组）
        String magicHex = bytesToHex(magicBytes).toUpperCase();
        log.debug("文件魔数（前8字节16进制）：{}", magicHex.substring(0, 16));

        // PDF：%PDF → 0x25 0x50 0x44 0x46
        if (magicBytes.length >= 4 &&
                magicBytes[0] == 0x25 && magicBytes[1] == 0x50 &&
                magicBytes[2] == 0x44 && magicBytes[3] == 0x46) {
            return "application/pdf";
        }

        // JPG/JPEG：FF D8 FF → 0xFF 0xD8 0xFF
        if (magicBytes.length >= 3 &&
                (magicBytes[0] & 0xFF) == 0xFF && (magicBytes[1] & 0xFF) == 0xD8 &&
                (magicBytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        // PNG：89 50 4E 47 0D 0A 1A 0A
        if (magicBytes.length >= 8 &&
                (magicBytes[0] & 0xFF) == 0x89 && (magicBytes[1] & 0xFF) == 0x50 &&
                (magicBytes[2] & 0xFF) == 0x4E && (magicBytes[3] & 0xFF) == 0x47 &&
                (magicBytes[4] & 0xFF) == 0x0D && (magicBytes[5] & 0xFF) == 0x0A &&
                (magicBytes[6] & 0xFF) == 0x1A && (magicBytes[7] & 0xFF) == 0x0A) {
            return "image/png";
        }

        // GIF：GIF87a/GIF89a → 0x47 0x49 0x46 0x38
        if (magicBytes.length >= 6 &&
                magicBytes[0] == 'G' && magicBytes[1] == 'I' && magicBytes[2] == 'F' &&
                magicBytes[3] == '8' && (magicBytes[4] == '7' || magicBytes[4] == '9') && magicBytes[5] == 'a') {
            return "image/gif";
        }

        // DOCX/XLSX/PPTX（Office 2007+）：PK → 0x50 0x4B 0x03 0x04（本质是ZIP格式）
        if (magicBytes.length >= 4 &&
                magicBytes[0] == 0x50 && magicBytes[1] == 0x4B &&
                magicBytes[2] == 0x03 && magicBytes[3] == 0x04) {
            // 简单区分：DOCX包含word/document.xml，XLSX包含xl/workbook.xml，这里简化返回通用类型（或进一步读取流判断）
            return "application/vnd.openxmlformats-officedocument";
        }
        return "application/octet-stream";
    }

    /**
     * s3文件上传
     *
     * @param file 上传的文件
     * @return: com.ruoyi.file.domain.FileInfo
     * @author: zhanliangliang
     * @time: 2024/1/10 9:54
     */
    private FileInfo uploadFileToS3(MultipartFile file) throws Exception {
        FileInfo fileInfo = new FileInfo();
        //原文件名
        String originalFileName = file.getOriginalFilename();

        try {
            FileUploadUtils.assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        } catch (Exception e) {
            throw new ServiceException("该文件类型不允许上传！");
        }

        //获取上传的文件名
        String fileKey = FileUploadUtils.extractFilename(file);
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            ObjectMetadata objectMetadata = new ObjectMetadata();
            //设置标准http消息头（元数据）
            objectMetadata.setHeader("Cache-Control", "no-cache");
            objectMetadata.setContentType(file.getContentType());
            //设置内容长度
            objectMetadata.setContentLength(inputStream.available());
            awsS3Client.putObject(new PutObjectRequest(
                    this.bucketName,
                    fileKey,
                    inputStream,
                    objectMetadata
            ));
            //将上传了的文件生成一个url连接，可以直接通过url连接访问文件
            fileInfo.setFileId(IdUtil.fastUUID());
            fileInfo.setFileName(originalFileName);
            fileInfo.setFileKey(fileKey);
            fileInfo.setFileSize(file.getSize());
            fileInfo.setCreateTime(new Date());
        } catch (Exception e) {
            log.error("文件[{}]上传失败,错误信息：{}", originalFileName, e.toString());
            throw e;
        } finally {
            IoUtils.closeQuietly(inputStream);
        }
        return fileInfo;
    }

    /**
     * s3文件下载
     * @param fileKey 下载的文件 s3 key
     * @param fileName 下载的文件名字
     * @author: zhouming
     * @date: 2025/4/15 9:54
     * @return: S3ObjectInputStream s3文件流
     */
    private S3ObjectInputStream getFileFromS3(String fileKey, String fileName) {
        boolean exist = awsS3Client.doesObjectExist(bucketName, fileKey);
        if (!exist) {
            String errorMsg = StringUtils.format("文件[{}]不存在！", fileName);
            log.error(errorMsg);
            throw new CustomException(errorMsg);
        }

        try {
            S3Object s3Object = awsS3Client.getObject(bucketName, fileKey);
            return s3Object.getObjectContent();
        } catch (Exception e) {
            log.error("文件下载失败, 异常信息：{}", e.toString());
            throw new CustomException("文件下载失败！", e);
        }
    }

}
