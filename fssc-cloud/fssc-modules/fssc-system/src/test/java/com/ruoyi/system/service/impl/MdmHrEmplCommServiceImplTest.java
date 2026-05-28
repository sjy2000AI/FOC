package com.ruoyi.system.service.impl;

import com.ruoyi.system.service.IMdmHrEmplCommService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 员工通讯信息测试类
 * @date 2024/3/19 18:10
 */
@SpringBootTest
class MdmHrEmplCommServiceImplTest {

    @Autowired
    private IMdmHrEmplCommService mdmHrEmplCommService;

    @Test
    void deleteByUserIds() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < 1500; i++) {
            list.add(i + "1");
        }
        boolean result = mdmHrEmplCommService.deleteByUserIds(list);
        Assertions.assertTrue(result);
    }
}
