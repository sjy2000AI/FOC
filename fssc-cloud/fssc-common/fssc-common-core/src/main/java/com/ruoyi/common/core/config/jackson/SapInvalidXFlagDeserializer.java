package com.ruoyi.common.core.config.jackson;

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.ruoyi.common.core.constant.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 将接口中SAP字段的删除标记的 X 标识转换为 1
 * @date 2024/1/15 13:41
 */
@Slf4j
@Component
public class SapInvalidXFlagDeserializer extends JsonDeserializer<Integer> {
    @Override
    public Integer deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        int flag = CommonConstants.NORMAL;
        if (ObjectUtil.isEmpty(jsonParser)) {
            return flag;
        }
        if ("X".equalsIgnoreCase(jsonParser.getText())) {
            flag = CommonConstants.DELETED;
        }
        return flag;
    }

    @Override
    public Integer getNullValue(DeserializationContext deserializationContext) throws JsonMappingException {
        return CommonConstants.NORMAL;
    }
}
