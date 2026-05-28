package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @auther yangmingrui
 * @version 1.0
 * @description: 将SAP推送的8位日期类型的字符串转换为date
 * @date 2024-4-18 17:12:46
 */
@Slf4j
public class SapNumberTypeDeserializer extends JsonDeserializer<BigDecimal> {
    @Override
    public BigDecimal deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        if (ObjectUtil.isEmpty(jsonParser) || ObjectUtil.isEmpty(jsonParser.getText())) {
            return null;
        }
        String jsonStr = jsonParser.getText().trim();
        if(jsonStr.endsWith("-")){
            jsonStr = "-"+jsonStr.substring(0, jsonStr.length() - 1);
        }
        return NumberUtil.toBigDecimal(jsonStr);
    }
}
