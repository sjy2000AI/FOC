package cn.wilmar.acrc.service;

import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 阿里TongYi大模型服务
 * @date 2025/3/10 17:43
 */
public interface ITongYiAiService {

    /**
     * 调用TongYi大模型服务识别图片信息
     *
     * @param serviceName 提示词对应的服务名称
     * @return: java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/3/11 10:16
     */
    List<Map<String, Object>> getPictureInfo(String serviceName, String base64Data);

    /**
     * 调用TongYi大模型服务识别纯文字信息
     *
     * @param serviceName 提示词对应的服务名称
     * @param content     文字内容
     * @return: java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/3/11 10:21
     */
    List<Map<String, Object>> getCharacterInfo(String serviceName, String content);
}
