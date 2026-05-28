package com.ruoyi.file.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.file.domain.vo.FileFormInfoVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单附件操作测试类
 * @date 2024/3/26 8:49
 */
@SpringBootTest
class FormFileControllerTest {

    @Autowired
    private FormFileController formFileController;

    @Test
    void getByBusinessId() {
        String businessId = "businessId4";
        R<List<FileFormInfo>> result = formFileController.getByBusinessId(businessId);
        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData(), "根据businessId查询失败！");
        Assertions.assertFalse(result.getData().isEmpty());
    }

    @Test
    void getByCondition() {
        FileFormInfoVO fileFormInfoVO = new FileFormInfoVO();
        fileFormInfoVO.setBusinessId("businessId4");
        fileFormInfoVO.setFileBussType("btTest6");
        R<List<FileFormInfo>> result = formFileController.getByCondition(fileFormInfoVO);
        Assertions.assertEquals(200, result.getCode());
        Assertions.assertFalse(result.getData().isEmpty());
    }

    @Test
    void saveFile() {
        ValidateList<FileFormInfo> list = new ValidateList<>();
        for (int i = 0; i < 5; i++) {
            FileFormInfo fileFormInfo = new FileFormInfo();
            fileFormInfo.setFileBussType("btTest" + i);
            fileFormInfo.setFileKey("fileKeyTest" + i);
            fileFormInfo.setFileSize(i + 1L);
            fileFormInfo.setFileName("fileNameTest" + i);
            fileFormInfo.setFileSource("S3");
            fileFormInfo.setFileType(".xlsx");
            fileFormInfo.setFileUrl("http://test.wilmar.cn/" + i);
            fileFormInfo.setBusinessId("businessId" + i);
            list.add(fileFormInfo);
        }
        R result = formFileController.saveFile(list);
        Assertions.assertEquals(200, result.getCode());
    }

    @Test
    void deleteFile1() {
        R result = formFileController.deleteFile(new Long[]{1L, 2L});
        Assertions.assertEquals(500, result.getCode());
    }

    @Test
    void deleteFile2() {
        R result = formFileController.deleteFile(new Long[]{1L, 2L});
        Assertions.assertEquals(200, result.getCode());
    }

    @Test
    void deleteFileLogical() {
        R result = formFileController.deleteFileLogical(new Long[]{3L, 4L});
        Assertions.assertEquals(200, result.getCode());
    }
}
