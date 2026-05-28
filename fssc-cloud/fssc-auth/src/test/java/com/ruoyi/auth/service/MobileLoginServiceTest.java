package com.ruoyi.auth.service;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import com.ruoyi.auth.constant.Constants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MobileLoginServiceTest {

    @Mock
    private RedisService redisService;

    @InjectMocks
    private MobileLoginService mobileLoginService;

    private Map<String, Object> params;

    @Before
    public void setUp() {
        params = new HashMap<>(2);
        params.put("corpid", "mockedCorpId");
        params.put("corpsecret", "mockedSecretId");
    }

    @Test
    public void testGetWxAccessTokenFromCache() {
        // Given
        String cachedToken = "cachedAccessToken";
        when(redisService.getCacheObject(anyString())).thenReturn(cachedToken);

        // When
        String token = mobileLoginService.getWxAccessToken();

        // Then
        verify(redisService).getCacheObject(Constants.WECHAT_TOKEN_KEY);
        verifyNoMoreInteractions(redisService);
        assertEquals(cachedToken, token);
    }

    @Test
    public void testGetWxAccessTokenFromWechat() {
        // Given
        String url = "https://qyapi.weixin.qq.com/cgi-bin/gettoken";
        String mockedAccessToken = "mockedAccessToken";
        String responseBody = "{\"access_token\":\"" + mockedAccessToken + "\",\"expires_in\":7200}";
        when(redisService.getCacheObject(anyString())).thenReturn(null);
        doAnswer(invocation -> {
            HttpRequest.get(url)
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body(responseBody.getBytes());
            return null;
        }).when(redisService).setCacheObject(anyString(), anyString(), anyLong(), any(TimeUnit.class));

        // When
        String token = mobileLoginService.getWxAccessToken();

        // Then
        verify(redisService).getCacheObject(Constants.WECHAT_TOKEN_KEY);
        verify(redisService).setCacheObject(Constants.WECHAT_TOKEN_KEY, mockedAccessToken, 7195L, TimeUnit.SECONDS);
        assertEquals(mockedAccessToken, token);
    }

    @Test
    public void testGetWxAccessTokenWithError() {
        // Given
        String errorResponseBody = "{\"errcode\":40013,\"errmsg\":\"invalid corpsecret\"}";
        when(redisService.getCacheObject(anyString())).thenReturn(null);
        doAnswer(invocation -> {
            HttpRequest.get((String) invocation.getArguments()[0])
                    .contentType(ContentType.JSON.getValue())
                    .charset(CharsetUtil.CHARSET_UTF_8)
                    .form(params)
                    .execute()
                    .body(errorResponseBody.getBytes());
            return null;
        }).when(redisService).setCacheObject(anyString(), anyString(), anyLong(), any(TimeUnit.class));

        // When
        try {
            mobileLoginService.getWxAccessToken();
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            // Then
            verify(redisService).getCacheObject(Constants.WECHAT_TOKEN_KEY);
            verify(redisService, never()).setCacheObject(anyString(), anyString(), anyLong(), any(TimeUnit.class));
            assertEquals("获取企业微信access token出现异常，invalid corpsecret", e.getMessage());
        }
    }
}
