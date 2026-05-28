package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.common.core.config.jackson
 * @ClassName: FlexibleDateDeserializer
 * @Description: 将日期字符串转换为Date类型
 * @Author: yangmingrui
 * @CreateAt: 2024-08-29 15:25
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-29 15:25
 * @Comments: 将日期字符串转换为Date类型
 * @version: V1.0
 */
public class FlexibleDateDeserializer extends JsonDeserializer<Date> {

    private static final String[] DATE_FORMATS = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd"};
    @Override
    public Date deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        if (ObjectUtil.isEmpty(jsonParser) || ObjectUtil.isEmpty(jsonParser.getText())) {
            return null;
        }else{
            String dateStr = jsonParser.getText().trim();
            for (String format : DATE_FORMATS) {
                try {
                    return new SimpleDateFormat(format).parse(dateStr);
                } catch (ParseException e) {
                    // 忽略错误，尝试下一个格式
                }
            }
            throw new IllegalArgumentException("无法解析日期: " + dateStr);
        }
    }
}
