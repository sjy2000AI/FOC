package com.ruoyi.common.core.config.jackson;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: String数组转逗号拼接的字符串
 * @date 2025/3/17 14:05
 */
public class ArrayToStringDeserializer extends JsonDeserializer<String> {
    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
        // 读取 JSON 中的 String[]
        String[] stringArray = p.readValueAs(String[].class);
        // 处理空数组或空值
        if (stringArray == null || stringArray.length == 0) {
            return ""; //
        }
        return String.join(",", stringArray);
    }
}
