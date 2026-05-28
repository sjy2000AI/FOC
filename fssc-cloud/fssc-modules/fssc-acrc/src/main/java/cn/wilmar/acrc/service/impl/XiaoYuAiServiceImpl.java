package cn.wilmar.acrc.service.impl;

import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IXiaoYuAiService;
import cn.wilmar.acrc.util.XiaoYuStreamingResponseParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author fanbinbingv
 * @version 1.0
 * @description: 阿里大模型接口
 * @date 2025/09/18 10:19
 */
@Slf4j
@Service
public class XiaoYuAiServiceImpl implements IXiaoYuAiService {

    @Value("${xiaoyu.ai.base-url:https://esbapit.wilmar.cn/v1/ai-api/difyagent}")
    private String baseUrl;

    @Value("${xiaoyu.ai.app-key}")
    private String appKey;

    @Value("${xiaoyu.ai.app-secret}")
    private String appSecret;

    @Value("${xiaoyu.ai.user}")
    private String user;

    private final HttpMuleService httpMuleService;

    private final RedisService redisService;

    // Redis key
    private static final String XIAOYU_AI_TOKEN_KEY = "xiaoyu:ai:token:"; // 后面会拼接appKey
    // 设置5小时
    private static final long TOKEN_EXPIRE_HOURS = 5;

    // 文件类型映射
    private static final Map<String, String> FILE_EXTENSION_MAP = new HashMap<>();

    static {
        FILE_EXTENSION_MAP.put("image/png", "png");
        FILE_EXTENSION_MAP.put("image/jpeg", "jpg");
        FILE_EXTENSION_MAP.put("image/jpg", "jpg");
        FILE_EXTENSION_MAP.put("image/webp", "webp");
        FILE_EXTENSION_MAP.put("image/gif", "gif");
    }

    @Autowired
    public XiaoYuAiServiceImpl(HttpMuleService httpMuleService, RedisService redisService) {
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
    }

    /**
     * 获取Token（内部使用）- 使用RedisService管理
     */
    private String getToken() {
        String redisKey = XIAOYU_AI_TOKEN_KEY + appKey;

        // 先从Redis中获取token
        String cachedToken = redisService.getCacheObject(redisKey);
        if (cachedToken != null) {
            log.info("从Redis获取小鱼AI Token成功，剩余有效期: {}秒", redisService.getExpire(redisKey));
            return cachedToken;
        }

        // Redis中没有token，重新获取
        String url = baseUrl + "/token";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("appKey", appKey);
        requestBody.put("appSecret", appSecret);

        // 构建请求头
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_EPM);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_XIAOYU_AI);
        headers.put("Content-Type", "application/json");

        try {
            log.info("请求小鱼AI Token: {}", url);
            String response = httpMuleService.doPost(
                    url,
                    JSONUtil.toJsonStr(requestBody),
                    headers,
                    "小鱼AI获取Token接口",
                    InterfaceType.XIAOYU_AI
            );

            if (StringUtils.hasText(response)) {
                ObjectMapper objectMapper = new ObjectMapper();
                Map<String, Object> responseMap = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
                });

                if (responseMap.containsKey("token")) {
                    String newToken = (String) responseMap.get("token");

                    // 将token存入Redis，设置5小时过期时间
                    redisService.setCacheObject(redisKey, newToken, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

                    log.info("成功获取小鱼AI Token并存入Redis，有效期: {}小时", TOKEN_EXPIRE_HOURS);
                    return newToken;
                } else {
                    log.error("获取Token失败，响应中未包含token字段: {}", response);
                }
            } else {
                log.error("获取Token失败，响应为空");
            }
        } catch (Exception e) {
            log.error("获取Token失败", e);
            throw new ServiceException("获取小鱼AI Token失败");
        }
        throw new ServiceException("获取小鱼AI Token失败");
    }

    public List<Map<String, Object>> getFileInfo(String aiPrompt, String base64Data, String contentType) {
        try {
            // 1. 获取Token
            String token = getToken();
            if (!StringUtils.hasText(token)) {
                throw new ServiceException("获取Token失败");
            }

            // 2.. 上传文件到小鱼AI
            String fileId = uploadFileToXiaoYu(base64Data, contentType, token, user);
            if (!StringUtils.hasText(fileId)) {
                throw new ServiceException("文件上传失败，未获取到有效的文件ID");
            }

            // 3. 构建对话请求
            String requestBody = buildChatRequest(fileId, aiPrompt, contentType);

            // 4. 发送对话请求（使用原有的doPost方法）
            String chatUrl = baseUrl + "/chat/chat-messages";
            Map<String, String> chatHeaders = buildHeaders(token);

            String response = httpMuleService.doPost(
                    chatUrl,
                    requestBody,
                    chatHeaders,
                    "小鱼AI识别文件接口",
                    InterfaceType.XIAOYU_AI
            );

            // 解析流式响应为标准JSON 取rows
            String jsonResponse = XiaoYuStreamingResponseParser.parseToSimpleResponse(response);

            // 8. 解析响应
            return parseJsonToList(jsonResponse);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("小鱼AI图片分析失败", e);
            throw new ServiceException("小鱼AI图片分析失败: " + e.getMessage());
        }

    }

    /**
     * 快速转换JSONArray到List<Map<String, Object>>
     */
    public static List<Map<String, Object>> convertJsonArrayToMapList(JSONArray jsonArray) {
        List<Map<String, Object>> result = new ArrayList<>();

        if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject != null) {
                    result.add(jsonObject.toBean(Map.class));
                }
            }
        }
        return result;
    }

    /**
     * json转List<Map<String, Object>>
     */
    public static List<Map<String, Object>> parseJsonToList(String jsonResponse) {
        try {
            JSONObject jsonObject = JSONUtil.parseObj(jsonResponse);
            JSONArray rowsArray = jsonObject.getJSONArray("rows");
            return convertJsonArrayToMapList(rowsArray);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * 上传图片到小鱼AI获取文件ID
     */
    private String uploadFileToXiaoYu(String base64Data, String contentType, String token, String user) {
        try {
            // 处理base64数据
            ProcessedBase64 processed = processBase64Data(base64Data);
            processed.fileType = contentType;
            if (processed == null || processed.fileBytes == null) {
                log.error("Base64数据处理失败");
                return null;
            }

            // 生成安全的文件名
            String safeFileName = generateSafeFileName(processed.fileType);
            log.info("开始上传文件到小鱼AI，文件名: {}, 文件类型: {}, 文件大小: {} bytes",
                    safeFileName, processed.fileType, processed.fileBytes.length);

            File tempFile = File.createTempFile("upload", " " + safeFileName);
            Files.write(tempFile.toPath(), processed.fileBytes);

            // 调用文件上传接口
            String url = baseUrl + "/chat/files/upload";
            HttpResponse response = httpMuleService.uploadFile(
                    url,
                    tempFile,
                    safeFileName,
                    processed.fileType,
                    user,
                    token,
                    "小鱼AI文件上传接口",
                    InterfaceType.XIAOYU_AI
            );

            log.info("小鱼AI文件上传响应状态: {}", response.getStatus());
            if (response.isOk()) {
                JSONObject responseData = JSONUtil.parseObj(response.body());
                String fileId = responseData.getStr("id");
                log.info("文件上传成功，文件ID: {}", fileId);
                return fileId;
            } else {
                log.error("小鱼AI文件上传失败，状态码: {}, 响应: {}", response.getStatus(), response.body());
                return null;
            }
        } catch (Exception e) {
            log.error("上传图片到小鱼AI异常", e);
            return null;
        }
    }

    /**
     * 处理base64数据
     */
    private ProcessedBase64 processBase64Data(String base64Data) {
        try {
            if (StringUtils.isBlank(base64Data)) {
                return null;
            }

            ProcessedBase64 processed = new ProcessedBase64();

            // 分离base64前缀和数据
            if (base64Data.contains(",")) {
                String[] parts = base64Data.split(",", 2);
                processed.prefix = parts[0];
                processed.pureBase64 = parts[1];

                // 从前缀中提取文件类型
                if (processed.prefix.contains(";")) {
                    String[] prefixParts = processed.prefix.split(";");
                    if (prefixParts[0].startsWith("data:")) {
                    }
                }
            } else {
                processed.pureBase64 = base64Data;
            }

            // 解码base64
            processed.fileBytes = Base64.getDecoder().decode(processed.pureBase64);
            return processed;
        } catch (Exception e) {
            log.error("处理base64数据异常", e);
            return null;
        }
    }

    /**
     * 生成安全的文件名
     */
    private String generateSafeFileName(String fileType) {
        String extension = "png";
        if (fileType != null) {
            if (fileType.contains("jpeg") || fileType.contains("jpg")) {
                extension = "jpg";
            } else if (fileType.contains("gif")) {
                extension = "gif";
            } else if (fileType.contains("webp")) {
                extension = "webp";
            } else if (fileType.contains("pdf")) {
                extension = "pdf";
            }
        }
        return "file" + System.currentTimeMillis() +
                UUID.randomUUID().toString().substring(0, 8) + "." + extension;
    }

    // 构建请求头
    private Map<String, String> buildHeaders(String token) {
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_XIAOYU_AI);
        headers.put("Authorization", token); // 添加Bearer前缀
        headers.put("Content-Type", "application/json");
        return headers;
    }

    // 构建对话请求
    private String buildChatRequest(String fileId, String aiPrompt, String contentType) {
        Map<String, Object> requestBody = new HashMap<>();

        // 输入参数
        Map<String, String> inputs = new HashMap<>();
        inputs.put("company_name", aiPrompt);
        requestBody.put("inputs", inputs);

        // 查询内容
        requestBody.put("query", "解析");
        requestBody.put("response_mode", "streaming");
        requestBody.put("conversation_id", "");
        requestBody.put("user", user);

        // 文件信息
        List<Map<String, String>> files = new ArrayList<>();
        Map<String, String> fileInfo = new HashMap<>();
        if (contentType.startsWith("image")) {
            fileInfo.put("type", "image");
        } else {
            fileInfo.put("type", "document");
        }
        fileInfo.put("transfer_method", "local_file");
        fileInfo.put("upload_file_id", fileId);
        files.add(fileInfo);
        requestBody.put("files", files);
        return JSONUtil.toJsonStr(requestBody);
    }


    @Override
    public List<Map<String, Object>> getCharacterInfo(String aiPrompt, String content) {
        try {
            // 1. 获取Token
            String token = getToken();

            // 2. 构建对话请求
            Map<String, Object> requestBody = new HashMap<>();

            // 输入参数
            Map<String, String> inputs = new HashMap<>();
            inputs.put("company_name", aiPrompt);
            requestBody.put("inputs", inputs);
            // 查询内容
            requestBody.put("query", content);
            requestBody.put("response_mode", "streaming");
            requestBody.put("conversation_id", "");
            requestBody.put("user", user);
            requestBody.put("files", Collections.emptyList());

            // 3. 发送对话请求
            Map<String, String> headers = new HashMap<>();
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_EPM);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_XIAOYU_AI);
            headers.put("Authorization", token);
            headers.put("Content-Type", "application/json");

            String url = baseUrl + "/chat/chat-messages";
            String response = httpMuleService.doPost(
                    url,
                    JSONUtil.toJsonStr(requestBody),
                    headers,
                    "小鱼AI识别文字接口",
                    InterfaceType.XIAOYU_AI
            );
            String jsonResponse = XiaoYuStreamingResponseParser.parseToSimpleResponse(response);

            // 4. 解析响应
            return parseJsonToList(jsonResponse);
        } catch (Exception e) {
            log.error("小鱼AI文本分析失败", e);
            throw new ServiceException("小鱼AI文本分析失败: " + e.getMessage());
        }
    }

    /**
     * 处理后的base64数据容器
     */
    private static class ProcessedBase64 {
        String prefix;
        String pureBase64;
        String fileType;
        byte[] fileBytes;
    }
}
