package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.ITongYiAiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 阿里大模型接口
 * @date 2025/3/11 10:19
 */
@Slf4j
@Service
public class TongYiAiServiceImpl implements ITongYiAiService {

    private static final String TONGYI_AI_PIC_URL = "TONGYI_AI_PIC_URL";
    private static final String TONGYI_AI_CHAR_URL = "TONGYI_AI_CHAR_URL";

    private static final String BASE64_PREFIX = "data:image/png;base64,";
    private final HttpMuleService httpMuleService;

    private final RedisService redisService;

    @Autowired
    public TongYiAiServiceImpl(HttpMuleService httpMuleService, RedisService redisService) {
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
    }

    @Override
    public List<Map<String, Object>> getPictureInfo(String serviceName, String base64Data) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + TONGYI_AI_PIC_URL);
        if (StringUtils.isEmpty(url)) {
            throw new ServiceException("未获取到阿里大模型识别图片的接口地址！");
        }
        url = url.replace("{service}", serviceName);
        if (!base64Data.startsWith("data:image")) {
            base64Data = BASE64_PREFIX.concat(base64Data);
        }
        Map<String, String> body = Map.of("image", base64Data);
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_EPM);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_ALIYUN);
        String response = httpMuleService.doPost(url, JSONUtil.toJsonStr(body), headers, "阿里大模型识别图片的接口", InterfaceType.TONGYI_AI);
        if (StringUtils.isNotEmpty(response)) {
            return pictureJsonToList(response);
        }
        return ListUtil.empty();
    }

    @Override
    public List<Map<String, Object>> getCharacterInfo(String serviceName, String content) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + TONGYI_AI_CHAR_URL);
        if (StringUtils.isEmpty(url)) {
            throw new ServiceException("未获取到阿里大模型识别文字的接口地址！");
        }
        url = url.replace("{service}", serviceName);
        Map<String, String> map = Map.of("content", content, "role", "user");
        List<Map<String, String>> message = List.of(map);
        Map<String, List<Map<String, String>>> body = Map.of("messages", message);
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_EPM);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_ALIYUN);
        String response = httpMuleService.doPost(url, JSONUtil.toJsonStr(body), headers, "阿里大模型识别文字的接口", InterfaceType.TONGYI_AI);
        if (StringUtils.isNotEmpty(response)) {
            return charJsonToList(response);
        }
        return ListUtil.empty();
    }

    private List<Map<String, Object>> pictureJsonToList(String json) {
        List<Map<String, Object>> result = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            // 将 JSON 解析为 Map
            Map<String, Object> rootMap = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
            });
            if (!(rootMap.get("rows") instanceof List<?>)) {
                result.add(rootMap);
                return result;
            }
            // 获取 rows 数组
            List<Map<String, Object>> rows = (List<Map<String, Object>>) rootMap.get("rows");
            // 用于存储最终结果的 List<Map<String, String>>
            // 遍历 rows 数组
            for (Map<String, Object> row : rows) {
                if (row.get("明细") instanceof List<?>) {
                    // 获取明细数组
                    List<Map<String, Object>> details = (List<Map<String, Object>>) row.get("明细");
                    // 遍历明细数组
                    for (Map<String, Object> detail : details) {
                        // 创建一个新的 Map，包含明细数据
                        Map<String, Object> newMap = new HashMap<>(detail);
                        // 遍历 row 的键值对，将非 "明细" 的字段添加到 newMap 中
                        for (Map.Entry<String, Object> entry : row.entrySet()) {
                            String key = entry.getKey();
                            if (!"明细".equals(key)) { // 排除 "明细" 字段
                                newMap.put(key, entry.getValue().toString());
                            }
                        }
                        // 将新的 Map 添加到结果中
                        result.add(newMap);
                    }
                } else {
                    result.add(row);
                }
            }
        } catch (IOException e) {
            log.error("解析大模型接口图片识别返回的数据出现异常，异常信息:", e);
        }
        return result;
    }

    private List<Map<String, Object>> charJsonToList(String json) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            // 将 JSON 解析为 Map
            Map<String, Object> rootMap = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
            });
            if (rootMap.get("messages") instanceof Map<?, ?>) {
                Map<String, Object> messageObj = (Map<String, Object>) rootMap.get("messages");
                if (null != messageObj.get("content")) {
                    Map<String, Object> rowsMap = objectMapper.readValue(messageObj.get("content").toString(), new TypeReference<Map<String, Object>>() {
                    });
                    if (rowsMap.get("rows") instanceof List<?>) {
                        return (List<Map<String, Object>>) rowsMap.get("rows");
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析大模型接口纯文本识别返回的数据出现异常，异常信息:", e);
        }
        return ListUtil.empty();
    }
}
