package com.ruoyi.common.core.utils.http;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.CookieStore;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.cookie.BasicClientCookie;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HTTP;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


/**
 * 基于apache httpclient封装的执行get/post工具
 *
 * @Author KongJie
 */
@SuppressWarnings({"deprecation", "unused"})
@Slf4j
public class HttpUtil {
    /**
     * 给请求添加请求头
     *
     * @param http
     * @param header
     */
    private static void addHeader(HttpRequestBase http, Map<String, String> header) {
        if (header == null || header.isEmpty()) {
            return;
        }
        //添加header
        for (Map.Entry<String, String> e : header.entrySet()) {
            http.addHeader(e.getKey(), e.getValue());
        }
    }

    /**
     * 执行get请求，cookies不填设为null即可
     *
     * @param params 格式：param1=A&param2=B
     * @author KongJie
     */
    public static Map<String, Object> doGet(String urlStr, String params, Map<String, String> header, String cookies) {
        //1. 创建httpclient
        CloseableHttpClient httpclient = null;
        if (cookies != null) {
            //设置cookies
            CookieStore cookieStore = new BasicCookieStore();
            BasicClientCookie cookie = new BasicClientCookie("JSESSIONID", cookies);
            cookieStore.addCookie(cookie);
            //创建httpClient
            httpclient = HttpClients.custom().setDefaultCookieStore(cookieStore).build();
        } else {
            httpclient = HttpClients.custom().build();
        }
        //2. get请求的参数直接拼接在url后面
        HttpGet get = null;
        if (!StringUtils.isEmpty(params)) {
            get = new HttpGet(urlStr + "?" + params);
        } else {
            get = new HttpGet(urlStr);
        }
        //3. 设置Cookie(这步似乎可以不做)
        if (!StringUtils.isEmpty(cookies)) {
            get.setHeader("Cookie", "JSESSIONID=" + cookies);  //装填cookie（上面装cookie可能不起作用）
        }
        //4. 设置请求头
        if (header != null) {
            addHeader(get, header);
        } else {  //默认请求头
            header = new HashMap<>();
            header.put("Connection", "keep-alive");
            header.put("Content-Type", "application/json");
            header.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36 Edg/115.0.1901.188");
            header.put("Accept", "application/json, text/plain, */*");
            addHeader(get, header);
        }
        //5. 发送请求
        try (CloseableHttpResponse response = httpclient.execute(get)) {
            //获取响应
            HttpEntity httpEntity = response.getEntity();
            if (httpEntity != null) {
                //获取响应的输入流
                InputStream is = httpEntity.getContent();
                byte[] bytes = new byte[is.available()];
                is.read(bytes);
                //将输入流转换为String
                String str = new String(bytes);
                is.close();
                return JSON.parseObject(str, Map.class);
            }
        } catch (Exception e) {
            log.error("get请求执行出错，", e);
        }
        return Collections.emptyMap();
    }

    /**
     * 执行post请求
     *
     * @param urlStr
     * @param header  请求头,一般带入null即可，使用默认请求头
     * @param params  请求体中的内容
     * @param cookies
     */
    public static Map<String, Object> doPost(String urlStr, Map<String, String> header, Map<String, String> params, String cookies) {
        //1. 创建httpclient
        CloseableHttpClient httpclient = null;
        if (cookies != null) {
            //设置cookies
            CookieStore cookieStore = new BasicCookieStore();
            BasicClientCookie cookie = new BasicClientCookie("JSESSIONID", cookies);
            cookieStore.addCookie(cookie);
            //创建httpClient
            httpclient = HttpClients.custom().setDefaultCookieStore(cookieStore).build();
        } else {
            httpclient = HttpClients.custom().build();
        }
        //2. 提取post请求的参数
        HttpPost post = new HttpPost(urlStr);
        if (params != null) {
            JSONObject EventTraceInput = new JSONObject();
            EventTraceInput.putAll(params);
            StringEntity s = new StringEntity(EventTraceInput.toString(), "utf-8");
            s.setContentType(new BasicHeader(HTTP.CONTENT_TYPE, "application/json"));
            post.setEntity(s);
        }
        //3. 设置请求头
        if (header != null) {
            addHeader(post, header);
        } else {  //默认请求头
            header = new HashMap<>();
            header.put("Connection", "keep-alive");
            header.put("Content-Type", "application/json");
            header.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36 Edg/115.0.1901.188");
            header.put("Accept", "application/json, text/plain, */*");
            addHeader(post, header);
        }
        //4. 发送请求
        try {
            HttpResponse httpResponse = httpclient.execute(post);
            // 获取响应输入流
            InputStream inStream = httpResponse.getEntity().getContent();
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    inStream, StandardCharsets.UTF_8));
            StringBuilder strber = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null)
                strber.append(line).append("\n");
            inStream.close();
            String resultStr = strber.toString();
            return JSON.parseObject(resultStr, Map.class);
        } catch (Exception e) {
            throw new CustomException("doPost请求执行出错");
        }

    }


}
