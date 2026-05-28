package com.wilmar.common.esign.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.redis.utils.SysConfigCacheUtil;
import com.wilmar.common.esign.constant.ESignConstant;
import com.wilmar.common.esign.domain.ESignResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhouming
 * @version 1.0
 * @description: ESign文件服务
 * @date 2025年4月12日 15:45
 */
@Slf4j
@Service
public class ESignFileService {

    private final RedisService redisService;

    private final RemoteFileService remoteFileService;

    @Autowired
    public ESignFileService(RedisService redisService, RemoteFileService remoteFileService) {
        this.redisService = redisService;
        this.remoteFileService = remoteFileService;
    }

    /**
     * 调用esign服务上传文件
     * @param fileInfo 要送签的文件信息
     * @return esign返回的file key
     * @throws Exception
     */
    public String upload(FileFormInfo fileInfo) throws Exception {
        R<byte[]> downloadRes = remoteFileService.downloadFile(fileInfo, SecurityConstants.INNER);
        if (Constants.FAIL == downloadRes.getCode()) {
            throw new ServiceException(downloadRes.getMsg());
        }

        String url = SysConfigCacheUtil.getCacheConfigKey(ESignConstant.ESIGN_FILE_UPLOAD_URL);
        //设置header信息
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FSSC3);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, SystemIdConstants.ESIGN);
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        // 构建请求参数
        String respEntity = HttpRequest.post(url)
                .addHeaders(headers)
                .contentType(ContentType.MULTIPART.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .form("file", downloadRes.getData(), fileInfo.getFileName())
                .execute()
                .body();
        log.error("ESign上传文件返回：{}, {}", headers.get(MuleHeaderContants.TRANS_ID), respEntity);
        //返回
        ESignResponse<Map<String, String>> uploadResp  = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        if(!uploadResp.isSuccess()){
            throw new Exception(uploadResp.getMsg());
        }

        return uploadResp.getData().get("fileKey");
    }

    /**
     * 直接获取下载文件流并上传到S3
     * @param fileUrl 文件的URL
     * @param s3Key S3中存储的key
     * @return S3中存储的key
     * @throws IOException
     */
    public String downloadAndUploadToS3(String fileUrl, String s3Key) throws IOException {
        return s3Key;
    }

}
