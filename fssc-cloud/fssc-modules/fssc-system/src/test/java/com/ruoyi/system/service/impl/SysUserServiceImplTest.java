package com.ruoyi.system.service.impl;

import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.service.ISysUserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 用户服务测试类
 * @date 2024/3/27 10:15
 */
@SpringBootTest
class SysUserServiceImplTest {

    @Autowired
    private ISysUserService sysUserService;

    @Test
    void selectUserInfoByUserName() {
        SysUser user = sysUserService.selectUserInfoByUserName("yangcheng6");
        Assertions.assertNotNull(user);
    }

    @Test
    void selectUserByHrId() {
        List<String> hrIds = new ArrayList<>();
        hrIds.add("86010085");
        hrIds.add("86010084");
        hrIds.add("85027513");
        List<SysUser> list = sysUserService.selectUserByHrId(hrIds);
        Assertions.assertNotNull(list, "未查询到数据！");
    }
}
