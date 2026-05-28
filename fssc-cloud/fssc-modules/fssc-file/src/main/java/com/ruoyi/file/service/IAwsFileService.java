package com.ruoyi.file.service;

import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.file.domain.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AWS S3文件存储服务
 * @date 2024/1/8 15:36
 */
public interface IAwsFileService {

    /**
     * AWS S3文件上传服务 单个文件上传
     * @param file 上传的文件
     * @return: FileInfo 文件在S3上的存储信息
     * @author: zhanliangliang
     * @time: 2024/1/8 15:38
     */
    FileInfo uploadFile(MultipartFile file) throws Exception;

    /**
     * AWS S3文件上传服务 多个文件上传
     * @param files 上传的文件
     * @return: java.util.List<com.ruoyi.file.domain.FileInfo>
     * @author: zhanliangliang
     * @time: 2024/1/9 10:59
     */
    List<FileInfo> uploadFile(MultipartFile[] files) throws Exception;

    /**
     * 从AWS S3下载文件
     * @param fileInfo 下载的文件对象
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/1/8 16:30
     */
    void downloadFile(HttpServletResponse response, FileInfo fileInfo) throws Exception;


    /**
     * 从AWS S3下载文件
     * @param fileInfo 下载的文件信息
     * @return: void
     * @author: zhouming
     * @time: 2024/1/8 16:30
     */
    byte[] downloadFile(FileFormInfo fileInfo) throws Exception;

    /**
     * 从AWS S3删除文件
     * @param fileInfo 要删除的文件
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/1/8 16:31
     */
    void deleteFile(FileInfo fileInfo) throws Exception;

    /**
     * 从AWS S3删除多个文件
     * @param fileInfoList 要删除的文件
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/1/10 16:33
     */
    void deleteFiles(List<FileInfo> fileInfoList) throws Exception;

    /**
     * 获取文件在S3上的url
     * @param fileKey
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/1/11 17:37
     */
    String getFileUrl(String fileKey) throws Exception;

    /**
     * 获取cvm的s3路径
     * @param fileKey
     * @return
     * @throws Exception
     */
    String getCvmFileUrl(String fileKey) throws Exception;

    /**
     * 获取文件类型
     */
    String getFileTypeByMagicNumber(String fileKey);

    /**
     * 转换base64
     */
    String downloadS3PdfToBase64(String fileKey);
}
