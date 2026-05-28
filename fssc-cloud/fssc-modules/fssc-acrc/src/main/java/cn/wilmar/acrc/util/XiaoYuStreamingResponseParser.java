package cn.wilmar.acrc.util;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.exception.CustomException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class XiaoYuStreamingResponseParser {

    private static final Pattern SSE_PATTERN = Pattern.compile("data:\\s*([\\s\\S]*?)(?=\\n\\n|\\r\\n\\r\\n|$)", Pattern.DOTALL);
    private static final String DONE_SIGNAL = "[DONE]";

    public static JSONObject parseStreamingResponse(String streamingResponse) {
        JSONObject result = new JSONObject();
        List<JSONObject> chunks = new ArrayList<>();
        StringBuilder fullContent = new StringBuilder();
        StringBuilder answerBuffer = new StringBuilder(); // 用于累积answer片段
        String finishReason = null;
        boolean isCompleted = false;

        try {
            log.debug("开始解析流式响应，长度: {}", streamingResponse.length());

            Matcher matcher = SSE_PATTERN.matcher(streamingResponse);
            int chunkCount = 0;

            while (matcher.find()) {
                chunkCount++;
                String data = matcher.group(1).trim();
                log.debug("解析chunk {}: {}", chunkCount, data);

                if (DONE_SIGNAL.equals(data)) {
                    log.debug("收到完成信号");
                    isCompleted = true;
                    continue;
                }
                try {
                    JSONObject chunk = JSONUtil.parseObj(data);
                    chunks.add(chunk);

                    // 累积answer字段的片段
                    String answer = chunk.getStr("answer");
                    if (answer != null && !answer.trim().isEmpty()) {
                        answerBuffer.append(answer);
                        log.debug("累积answer片段: {}", answer);
                    }

                    // 也提取直接的内容字段（如果有）
                    String content = getContentFromChunk(chunk);
                    if (content != null && !content.isEmpty()) {
                        fullContent.append(content);
                    }
                    // 检查结束原因
                    String reason = getFinishReason(chunk);
                    if (reason != null) {
                        finishReason = reason;
                        if ("stop".equals(reason)) {
                            isCompleted = true;
                            log.debug("收到停止信号");
                        }
                    }

                } catch (Exception e) {
                    log.warn("解析chunk失败 (chunk {}): {}", chunkCount, data, e);
                }
            }

            // 处理累积的完整answer
            String completeAnswer = answerBuffer.toString();

            // 构建标准化响应
            result.set("success", true);
            result.set("completed", isCompleted);
            result.set("content", fullContent.toString());
            result.set("finish_reason", finishReason);
            result.set("chunks_count", chunks.size());
            result.set("chunks", chunks);

            // 设置answer字段
            result.set("answer", answerBuffer.toString());

            log.info("解析完成: answer长度={}, {}",
                    completeAnswer.length(), completeAnswer);
        } catch (Exception e) {
            log.error("解析流式响应失败", e);
            result.set("success", false);
            result.set("error", "解析失败: " + e.getMessage());
            result.set("raw_response", streamingResponse.substring(0, Math.min(500, streamingResponse.length())));
        }
        return result;
    }

    /**
     * 转换chunks为完整的json内容
     *
     * @param chunk 返回的chunk
     * @return json
     */
    private static String getContentFromChunk(JSONObject chunk) {
        if (chunk.containsKey("content")) {
            return chunk.getStr("content");
        }
        return null;
    }

    /**
     * 获取结束原因
     *
     * @param chunk chunk
     * @return 结束原因
     */
    private static String getFinishReason(JSONObject chunk) {
        if (chunk.containsKey("finish_reason")) {
            return chunk.getStr("finish_reason");
        }
        return null;
    }

    /**
     * 解析json数据
     *
     * @param streamingResponse 返回的stream
     * @return 解析后的json数据
     */
    public static String parseToSimpleResponse(String streamingResponse) {
        JSONObject parsed = parseStreamingResponse(streamingResponse);
        if (parsed.getBool("success")) {
            return parsed.getStr("answer");
        } else {
            throw new CustomException("解析失败: " + parsed.getStr("error"));
        }
    }
}
