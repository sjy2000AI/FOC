package com.ruoyi.system.service.impl;

import com.ruoyi.system.RuoYiSystemApplication;
import com.ruoyi.system.service.ISysCfgBarcodeService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 生成businessId的测试类
 * @date 2024/3/17 17:45
 */
@SpringBootTest(classes = RuoYiSystemApplication.class)
class SysCfgBarcodeServiceTest {

    @Autowired
    private ISysCfgBarcodeService sysCfgBarcodeService;

    @Test
    void generateBusinessId() throws Exception {
        for (int i = 0; i < 10; i++) {
            String businessId = sysCfgBarcodeService.generateBusinessId("WI", "C02");
            System.out.println("businessId : " + businessId);
            Assertions.assertNotEquals("", businessId);
        }
    }
}
