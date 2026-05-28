package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 将SAP推送的8位日期类型的字符串转换为date
 * @date 2024/3/14 10:54
 */
@Slf4j
public class SapDateTypeDeserializer extends JsonDeserializer<Date> {
    @Override
    public Date deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        if (ObjectUtil.isEmpty(jsonParser) || ObjectUtil.isEmpty(jsonParser.getText()) || "00000000".equals(jsonParser.getText())) {
            return null;
        }
        return DateUtil.parse(jsonParser.getText());
    }
}
