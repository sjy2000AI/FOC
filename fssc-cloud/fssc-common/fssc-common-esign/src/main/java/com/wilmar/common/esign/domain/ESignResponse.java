package com.wilmar.common.esign.domain;

import com.wilmar.common.esign.enums.ESignCode;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhouming
 * @version 1.0
 * @description: ESign接口的响应信息主体
 * @date 2025年4月12日 14:59
 */
@Data
public class ESignResponse<T> implements Serializable {
    /** 成功 */
    public static final Integer SUCCESS = ESignCode.SUCCESS.getCode();
    //错误码，0-成功，其它数字均为失败
    private int errCode;
    //错误是否显示
    private String errShow;
    //错误消息
    private String msg;

    private T data;

    public <T> Boolean isSuccess()
    {
        return ESignCode.SUCCESS.getCode() == errCode;
    }

}
