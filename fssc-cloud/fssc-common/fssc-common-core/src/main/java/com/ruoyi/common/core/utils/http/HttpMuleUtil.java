package com.ruoyi.common.core.utils.http;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;

import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通过MULE调用外部系统接口的工具类
 * @date 2023/12/26 15:08
 */
public class HttpMuleUtil {

    /**
     * 通过MULE调用外部系统的GET请求
     * @param url 接口URL地址
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024-04-16 20:55:03
     */
    public static String doGet(String url, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.get(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的GET请求
     * @param url 接口URL地址
     * @param params URL参数
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2023/12/26 16:25
     */
    public static String doGet(String url, Map<String, Object> params, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.get(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .form(params)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的GET请求
     * @param url 接口URL地址
     * @param body 请求body
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/1/12 10:05
     */
    public static String doGet(String url, String body, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.get(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(body)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的POST请求
     * @param url 接口URL地址
     * @param body 请求的body
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2023/12/26 17:04
     */
    public static String doPost(String url, String body, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.post(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(body)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的POST请求
     * @param url 接口地址
     * @param params 请求参数
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/1/12 9:52
     */
    public static String doPost(String url, Map<String, Object> params, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.post(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .form(params)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的PUT请求
     * @param url 接口地址
     * @param body 请求的body
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024年3月25日 14:12
     */
    public static String doPut(String url, String body, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.put(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(body)
                .execute()
                .body();
    }

    /**
     * 通过MULE调用外部系统的PUT请求
     * @param url 接口地址
     * @param params 请求参数
     * @param headers 请求头信息
     *                参考MuleHeaderConstants类
     *                如果trans_id和submit_time为空，会自动赋值
     * @return: java.lang.String
     * @author: zhoum
     * @time: 2024年3月25日 14:12
     */
    public static String doPut(String url, Map<String, Object> params, Map<String, String> headers){
        //如果trans_id和submit_time为空，会自动赋值
        fillHeader(headers);
        return HttpRequest.put(url)
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .form(params)
                .execute()
                .body();
    }

    private static void fillHeader(Map<String, String> headers) {
        if(StringUtils.isEmpty(headers.get(MuleHeaderContants.TRANS_ID))){
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        }

        if(StringUtils.isEmpty(headers.get(MuleHeaderContants.SUBMIT_TIME))){
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        }
    }

}
