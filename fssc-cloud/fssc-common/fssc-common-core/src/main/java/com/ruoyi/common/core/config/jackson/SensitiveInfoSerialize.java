package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.util.DesensitizedUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.ruoyi.common.core.annotation.SensitiveInfo;

import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 脱敏字段序列化类型
 * @date 2025/6/10 15:01
 */
public class SensitiveInfoSerialize extends JsonSerializer<String> implements ContextualSerializer {
    private SensitiveInfo.SensitiveType type;

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        switch (type) {
            case ID_CARD:
                gen.writeString(DesensitizedUtil.idCardNum(value, 4, 4));
                break;
            case MOBILE_PHONE:
                gen.writeString(DesensitizedUtil.mobilePhone(value));
                break;
            case BANK_CARD:
                gen.writeString(DesensitizedUtil.bankCard(value));
                break;
            default:
                gen.writeString(value);
                break;
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        SensitiveInfo annotation = property.getAnnotation(SensitiveInfo.class);
        if (null != annotation) {
            this.type = annotation.value();
            return this;
        }
        return prov.findValueSerializer(property.getType(), property);
    }
}
