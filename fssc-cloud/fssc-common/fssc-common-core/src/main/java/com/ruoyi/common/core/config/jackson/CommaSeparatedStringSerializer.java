package com.ruoyi.common.core.config.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 将以逗号分隔的字符串序列化为数组
 * @date 2025/3/19 14:31
 */
public class CommaSeparatedStringSerializer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
        } else {
            String[] valueArray = value.split(",");
            gen.writeStartArray();
            for (String str : valueArray) {
                gen.writeString(str.trim());
            }
            gen.writeEndArray();
        }
    }
}
