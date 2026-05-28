package cn.wilmar.reimb.service.impl;

import cn.wilmar.reimb.config.SsoProperties;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: maycur相关的服务类
 * @date 2024/9/2 15:13
 */
class MaycurServiceImplTest {

    @Mock
    private RemoteUserService userService;

    @Mock
    private SsoProperties ssoProperties;

    @InjectMocks
    private MaycurServiceImpl maycurService;

    @BeforeEach
    public void setUp() {
        when(ssoProperties.getMaycurSecret()).thenReturn("7WveXqXxdWUY6zkRUHcR");
        when(ssoProperties.getMaycurentCode()).thenReturn("EC200306ZK3IDMW");
        when(ssoProperties.getMaycurUrl()).thenReturn("https://uat.maycur.com/sso");
    }

    @Test
    void getMaycurUrl_UserInfoSuccess_ReturnsUrl() {
        SysUser user = new SysUser();
        user.setUserHrId("86010085");
        R<SysUser> userResult = R.ok(user);

        when(userService.getUserByAd(anyString(), eq(SecurityConstants.INNER))).thenReturn(userResult);

        String adAccount = "zhanliangliang";
        String url = maycurService.getMaycurUrl(adAccount);

        assertNotNull(url);
        assertTrue(url.startsWith("https://uat.maycur.com/sso?"));
        assertTrue(url.contains("entCode=EC200306ZK3IDMW"));
        assertTrue(url.contains("userId=86010085"));
        assertTrue(url.contains("timestamp="));
        assertTrue(url.contains("token="));
        assertTrue(url.contains("language=zh"));
    }

    @Test
    void getMaycurUrl_UserInfoFail_ThrowsException() {
        R<SysUser> userResult = R.fail("User not found");

        when(userService.getUserByAd(anyString(), eq(SecurityConstants.INNER))).thenReturn(userResult);

        String adAccount = "zhanliangliang";

        ServiceException exception = assertThrows(ServiceException.class, () -> maycurService.getMaycurUrl(adAccount));

        assertEquals("益报销单点登录时，获取用户信息失败！User not found", exception.getMessage());
    }
}
