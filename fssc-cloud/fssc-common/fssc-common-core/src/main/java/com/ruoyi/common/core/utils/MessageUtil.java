package com.ruoyi.common.core.utils;

import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: I18N消息工具类
 * @Author: xinpu
 * @Date: 2024-01-25 10:40
 * @Version: v1.0
 **/
@Component
public class MessageUtil {
    @Setter
    private static MessageSource messageSource;
    @Autowired
    public void initMessageSource(MessageSource ms) {
        synchronized (MessageUtil.class){
            if(messageSource == null){
                setMessageSource(ms);
            }
        }
    }



    /**
     * @Description 获取消息
     * @param msgCode 消息编码
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-01-25 13:47
     */
    public static String getMessage(String msgCode){
        try {
            return messageSource.getMessage(msgCode, null, LocaleContextHolder.getLocale());
        }catch (NoSuchMessageException e){
            return msgCode;
        }
    }

    /**
     * @Description 获取多个消息
     * @param delimiter 多个消息分割符号，默认空
     * @param msgCodes 消息编码
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-01-25 13:48
     */
    public static String getMessage(String delimiter, @NotEmpty String... msgCodes){
        if(delimiter == null){
            // 为了保持分隔符不变，仅处理null情况
            delimiter = "";
        }
        List<String> output = new ArrayList<>();
        for (String msgCode : msgCodes) {
            output.add(getMessage(msgCode));
        }
        return String.join(delimiter,output);
    }

    /**
     * @Description 获取消息
     * @param msgCode 消息编码
     * @param args 消息内容参数
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-01-25 13:48
     */
    public static String getMessageParam(String msgCode, Object... args){
        try {
            return messageSource.getMessage(msgCode, args, LocaleContextHolder.getLocale());
        }catch (NoSuchMessageException e){
            return String.join(";", msgCode, Arrays.toString(args));
        }
    }
}