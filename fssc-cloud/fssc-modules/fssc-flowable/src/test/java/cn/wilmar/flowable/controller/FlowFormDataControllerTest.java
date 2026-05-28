package cn.wilmar.flowable.controller;

import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FormCommonData;
import com.ruoyi.common.core.domain.ValidateList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FlowFormDataController的单元测试
 * @date 2024/4/10 13:14
 */
@SpringBootTest
public class FlowFormDataControllerTest {


    @Autowired
    private FlowFormDataController flowFormDataController;

    @Test
    public void testSaveOrUpdate() throws Exception {
        FlowFormData flowFormData = new FlowFormData();
        String businessId = "SD20240415AR0020000002";
        flowFormData.setBusinessId(businessId);
        FormCommonData formCommonData = new FormCommonData();
        formCommonData.setBusinessId(businessId);
        formCommonData.setFormCode("AR002");
        flowFormData.setCommData(JSONUtil.toJsonStr(formCommonData));
        flowFormData.setFlowParams("1231321");
        flowFormDataController.saveOrUpdate(flowFormData);
        // Other necessary field initialization for flowFormData...
    }

    @Test
    public void testDeleteDraft() {
        FormCommonData formCommonData = new FormCommonData();
        String businessId = "SD20240415AR0020000002";
        formCommonData.setBusinessId(businessId);
        formCommonData.setFormCode("AR002");
        ValidateList<FormCommonData> list = new ValidateList<>();
        list.add(formCommonData);
        flowFormDataController.deleteDraft(list);
    }
}
