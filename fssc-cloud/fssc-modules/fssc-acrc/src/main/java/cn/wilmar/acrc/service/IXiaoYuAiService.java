package cn.wilmar.acrc.service;

import java.util.List;
import java.util.Map;

/**
 * @author fanbinbingv
 * @version 1.0
 * @description: 小鱼ai大模型服务
 * @date 2025/9/18 13:43
 */
public interface IXiaoYuAiService {

    /**
     * 图片识别和分析
     *
     * @param aiPrompt    aiPrompt
     * @param base64Data  base64
     * @param contentType 文件类型
     * @return 识别结果列表
     */
    List<Map<String, Object>> getFileInfo(String aiPrompt, String base64Data, String contentType);

    /**
     * 文本内容分析
     *
     * @param aiPrompt aiPrompt
     * @param content  文本内容
     * @return 分析结果列表
     */
    List<Map<String, Object>> getCharacterInfo(String aiPrompt, String content);
}
