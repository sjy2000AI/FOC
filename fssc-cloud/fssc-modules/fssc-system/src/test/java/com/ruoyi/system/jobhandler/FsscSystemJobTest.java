package com.ruoyi.system.jobhandler;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: JOB的单元测试类
 * @date 2024/3/20 17:19
 */
@SpringBootTest
class FsscSystemJobTest {

    @Autowired
    private FsscSystemJob fsscSystemJob;

    @Test
    void synMdmSapBukrs() {
    }

    @Test
    void synSapYwx() {
    }

    @Test
    void synSapVendorBukrs() {
    }

    @Test
    void synSapSalesLine() {
    }

    @Test
    void updateHrUser() {
        fsscSystemJob.updateHrUser();
    }

    @Test
    void updateHrOrg() {
        fsscSystemJob.updateHrOrg();
    }

    @Test
    void synControlAreas() {
        fsscSystemJob.synControlAreas();
    }
}
