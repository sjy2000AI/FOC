package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.common.core.utils
 * @className: JsonDateDeserializer
 * @description: 自定义Json转java bean
 * @author: guofeng5
 * @createAt: 2024-03-19 9:20
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-19 9:20
 * @comments: 将0000-00-00转换成null
 * @version: V1.0
 */
public class JsonDateDeserializer extends StdDeserializer<Date> {
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public JsonDateDeserializer() {
        super(Date.class);
    }
    @Override
    public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateStr = p.getText();
        try {
            if (StringUtils.isEmpty(dateStr) || "0000-00-00".equals(dateStr) || "00000000".equals(dateStr)) {
                return null; // 或者你可以返回一个特定的默认日期，例如new Date(0)
            }
            return DateUtil.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
}