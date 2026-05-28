package com.ruoyi.common.log.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.*;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.BusinessStatus;
import com.ruoyi.common.log.enums.InterfaceDirection;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通过MULE调用外部系统接口的工具类
 * @date 2023/12/26 15:08
 */
@Slf4j
@Service
public class HttpMuleService {

    private final AsyncLogService asyncLogService;

    @Autowired
    public HttpMuleService(AsyncLogService asyncLogService) {
        this.asyncLogService = asyncLogService;
    }

    /**
     * 通过MULE调用外部系统的GET请求
     *
     * @param url         接口URL地址
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024-04-16 20:55:03
     */
    public String doGet(String url, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.get(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.GET,
                    url,
                    null,
                    "",
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (HttpException e) {
            saveLog(
                    HttpMethod.GET,
                    url,
                    null,
                    "",
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的GET请求
     *
     * @param url         接口URL地址
     * @param params      URL参数
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2023/12/26 16:25
     */
    public String doGet(String url, Map<String, Object> params, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.get(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.GET,
                    url,
                    params,
                    "",
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.GET,
                    url,
                    params,
                    "",
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的GET请求
     *
     * @param url         接口URL地址
     * @param body        请求body
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/1/12 10:05
     */
    public String doGet(String url, String body, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.get(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .body(body)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.GET,
                    url,
                    null,
                    body,
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.GET,
                    url,
                    null,
                    body,
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的POST请求
     *
     * @param url         接口URL地址
     * @param body        请求的body
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2023/12/26 17:04
     */
    public String doPost(String url, String body, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.post(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .body(body)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.POST,
                    url,
                    null,
                    body,
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.POST,
                    url,
                    null,
                    body,
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的POST请求
     *
     * @param url         接口地址
     * @param params      请求参数
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/1/12 9:52
     */
    public String doPost(String url, Map<String, Object> params, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.post(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.POST,
                    url,
                    params,
                    "",
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.POST,
                    url,
                    params,
                    "",
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的PUT请求
     *
     * @param url         接口地址
     * @param body        请求的body
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024年3月25日 14:12
     */
    public String doPut(String url, String body, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.put(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .body(body)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.PUT,
                    url,
                    null,
                    body,
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.PUT,
                    url,
                    null,
                    body,
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的PUT请求
     *
     * @param url         接口地址
     * @param params      请求参数
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024年3月25日 14:12
     */
    public String doPut(String url, Map<String, Object> params, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.put(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.PUT,
                    url,
                    params,
                    "",
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.PUT,
                    url,
                    params,
                    "",
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的DELETE请求
     *
     * @param url         接口地址
     * @param body        请求的body
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024年3月25日 14:12
     */
    public String doDelete(String url, String body, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.delete(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .body(body)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.DELETE,
                    url,
                    null,
                    body,
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.DELETE,
                    url,
                    null,
                    body,
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    /**
     * 通过MULE调用外部系统的DELETE请求
     *
     * @param url         接口地址
     * @param params      请求参数
     * @param headers     请求头信息
     *                    参考MuleHeaderConstants类
     *                    如果trans_id和submit_time为空，会自动赋值
     * @param serviceDesc 接口描述
     * @param type        接口类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024年3月25日 14:12
     */
    public String doDelete(String url, Map<String, Object> params, Map<String, String> headers, String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        try {
            String respStr = HttpRequest.delete(url)
                    .addHeaders(headers)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body();
            saveLog(
                    HttpMethod.DELETE,
                    url,
                    params,
                    "",
                    respStr,
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);
            return respStr;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.DELETE,
                    url,
                    params,
                    "",
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw e;
        }
    }

    private static void fillHeader(Map<String, String> headers) {
        if (StringUtils.isEmpty(headers.get(MuleHeaderContants.TRANS_ID))) {
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        }

        if (StringUtils.isEmpty(headers.get(MuleHeaderContants.SUBMIT_TIME))) {
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        }
    }

    private void saveLog(HttpMethod httpMethod, String url, Map<String, Object> params, String body,
                         String result, int status, long costTime, Map<String, String> headers,
                         String serviceDesc, InterfaceType type, String errorMsg) {
        SysInterfaceLog sysInterfaceLog = new SysInterfaceLog();
        sysInterfaceLog.setRequestMethod(httpMethod.name());
        sysInterfaceLog.setUrl(url);
        sysInterfaceLog.setInterfaceType(type.getCode());
        sysInterfaceLog.setInterfaceDesc(serviceDesc);
        if (StringUtils.isNotEmpty(params)) {
            sysInterfaceLog.setRequestBody(JSONUtil.toJsonStr(params));
        }
        if (StringUtils.isNotEmpty(body)) {
            sysInterfaceLog.setRequestBody(body);
        }
        sysInterfaceLog.setTransId(headers.get(MuleHeaderContants.TRANS_ID));
        sysInterfaceLog.setTargetSysId(headers.get(MuleHeaderContants.TARGET_SYS_ID));
        sysInterfaceLog.setTargetSysId(headers.get(MuleHeaderContants.TARGET_SYS_ID));
        sysInterfaceLog.setDirection(InterfaceDirection.OUT.ordinal());
        sysInterfaceLog.setResponseResult(result);
        sysInterfaceLog.setStatus(status);
        sysInterfaceLog.setCostTime(costTime);
        sysInterfaceLog.setErrorMsg(errorMsg);
        sysInterfaceLog.setCreateTime(new Date());
        sysInterfaceLog.setRequestHeader(JSONUtil.toJsonStr(headers));
        try {
            asyncLogService.saveExiLog(sysInterfaceLog);
        } catch (Exception e) {
            log.error("保存调用MULE接口日志失败，", e);
        }
    }

    /**
     * @MethodName: buildUrlWithParams
     * @Description: 将参数拼接在请求url中
     * @Author: yangmingrui
     * @Date: 2025/5/7 13:29
     * @param: url 请求url地址
     * @param: params 请求参数
     * @return: java.lang.String
     */
    public String buildUrlWithParams(String url, Map<String, Object> params) {
        if (ObjectUtil.isEmpty(params)) {
            return url;
        }

        StringBuilder queryBuilder = new StringBuilder();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            // 跳过null值的参数
            if (value == null) {
                continue;
            }

            // 对键和值都进行URL编码
            String encodedKey = URLEncoder.encode(key, StandardCharsets.UTF_8);
            String encodedValue = URLEncoder.encode(value.toString(), StandardCharsets.UTF_8);

            if (!queryBuilder.isEmpty()) {
                queryBuilder.append("&");
            }
            queryBuilder.append(encodedKey).append("=").append(encodedValue);
        }

        if (queryBuilder.isEmpty()) {
            return url;
        }

        // 判断原始URL是否已有查询参数
        if (url.contains("?")) {
            return url + "&" + queryBuilder;
        } else {
            return url + "?" + queryBuilder;
        }
    }

    /**
     * 调用文件上传处理类
     *
     * @param url          地址
     * @param file         文件
     * @param safeFileName 文件名
     * @param fileType     文件类型
     * @param user         用户
     * @param token        token
     * @param serviceDesc  调用服务
     * @param type         类型
     * @return 返回调用结果
     */
    public HttpResponse uploadFile(String url, File file, String safeFileName,
                                   String fileType, String user, String token,
                                   String serviceDesc, InterfaceType type) {
        long beginTime = System.currentTimeMillis();
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", token);

        try {
            HttpResponse response = HttpUtil.createPost(url)
                    .header("Authorization", token)
                    .form("file", file, safeFileName, fileType)
                    .form("user", user)
                    .execute();

            saveLog(
                    HttpMethod.POST,
                    url,
                    null,
                    buildFormDataLog(file, safeFileName, fileType, user),
                    response.body(),
                    BusinessStatus.SUCCESS.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    null);

            return response;
        } catch (Exception e) {
            saveLog(
                    HttpMethod.POST,
                    url,
                    null,
                    buildFormDataLog(file, safeFileName, fileType, user),
                    "",
                    BusinessStatus.FAIL.ordinal(),
                    System.currentTimeMillis() - beginTime,
                    headers,
                    serviceDesc,
                    type,
                    e.getMessage());
            throw new CustomException("File upload failed", e);
        }
    }

    /**
     * 构建表单的保存日志数据
     *
     * @param file         文件
     * @param safeFileName 文件名
     * @param fileType     文件类型
     * @param user         用户
     * @return 返回string
     */
    private String buildFormDataLog(File file, String safeFileName, String fileType, String user) {
        Map<String, Object> formData = new HashMap<>();
        formData.put("file", safeFileName);
        formData.put("fileType", fileType);
        formData.put("user", user);
        formData.put("fileSize", file.length());
        return JSONUtil.toJsonStr(formData);
    }
}
