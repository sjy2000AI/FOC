package com.ruoyi.system.service.impl;

import com.ruoyi.system.api.domain.SysHrUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 用户异步处理的测试类
 * @date 2024/3/27 17:00
 */
@SpringBootTest
class AsyncUserServiceTest {

    @Autowired
    private AsyncUserService asyncUserService;

    @Test
    void clearUserCache() {
        List<SysHrUser> hrUsers = new ArrayList<>();
        SysHrUser hrUser = new SysHrUser();
        hrUser.setUserId("86010085");
        hrUsers.add(hrUser);
        SysHrUser hrUser1 = new SysHrUser();
        hrUser1.setUserId("86010086");
        hrUsers.add(hrUser1);
        Assertions.assertDoesNotThrow(() -> asyncUserService.clearUserCache(hrUsers));
    }
}
