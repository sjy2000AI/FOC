package cn.wilmar.flowable.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.api.fop.work.RemoteFopWorkService;
import cn.wilmar.flowable.api.domain.*;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.oa.SubmitFlowRequest;
import cn.wilmar.flowable.service.IFlowFormDataService;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IOaService;
import cn.wilmar.flowable.service.ITaskHistoryService;
import com.ruoyi.common.core.web.domain.AjaxResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FlowTaskServiceImp测试类
 * @date 2024/4/12 10:00
 */
class FlowTaskServiceImplTest {

    @Mock
    private IFlowInstanceService flowInstService;

    @Mock
    private ITaskHistoryService taskHistoryService;

    @Mock
    private IFlowFormDataService flowFormDataService;
    @Mock
    private RemoteFopWorkService remoteFopWorkService;
    @Mock
    private IOaService oaService;

    @InjectMocks
    private FlowTaskServiceImpl flowTaskService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testHandleFocTask() {
        // Arrange
        String businessId = "123";
        FocResultRequest focResultRequest = new FocResultRequest();
        focResultRequest.setDocumentNumber(businessId);

        FlowInstance flowInstance = new FlowInstance();
        flowInstance.setFlowInstanceId("123456789");

        List<FocResultRequest.FocTaskRecord> records = new ArrayList<>();
        FocResultRequest.FocTaskRecord record = new FocResultRequest.FocTaskRecord();
        records.add(record);

        focResultRequest.setApprovers(records);

        when(flowInstService.selectInstanceById(businessId)).thenReturn(flowInstance);
        when(taskHistoryService.saveBatch(any(List.class))).thenReturn(true);
        when(oaService.getUserInfo(any(String.class))).thenReturn(1L);
        when(oaService.submitWorkFlow(any(SubmitFlowRequest.class))).thenReturn(OAConstants.WORKFLOW_SUBMIT_SUCCESS);

        // Act
        boolean result = flowTaskService.handleFocTask(focResultRequest);

        // Assert
        Assertions.assertTrue(result);
    }

    @Test
    public void testNotifyFocApprove() {
        // 测试数杮准备
        String flowInstanceId = "123";
        FlowTaskResult taskResult = new FlowTaskResult();
        taskResult.setOaRequestId(flowInstanceId);
        taskResult.setCurrentOperatorNodeInfo(new FlowTaskResult.CurrentOperatorNodeInfoDTO());
        taskResult.getCurrentOperatorNodeInfo().setActionNode("Approve");

        FlowInstance flowInstance = new FlowInstance();
        flowInstance.setBusinessId("456");
        flowInstance.setApplicant("John");
        flowInstance.setBukrs("1000");
        flowInstance.setSubmitRound(1);
        flowInstance.setCreateTime(new Date());
        List<FlowInstance> flowInstances = new ArrayList<>();
        flowInstances.add(flowInstance);

        FormCommonData formCommonData = new FormCommonData();
        formCommonData.setBusinessType("Sales");
        formCommonData.setBusinessTypeTxt("Sales");
        formCommonData.setDepartment("Sales Department");
        formCommonData.setReason("Test reason");
        List<PaymentInfo> paymentInfo = new ArrayList<>();
        PaymentInfo paymentInfo1 = new PaymentInfo();
        paymentInfo1.setPayeeTxt("Payee1");
        PaymentInfo paymentInfo2 = new PaymentInfo();
        paymentInfo2.setPayeeTxt("Payee2");
        paymentInfo.add(paymentInfo1);
        paymentInfo.add(paymentInfo2);
        formCommonData.setPaymentInfo(paymentInfo);
        List<CostTypeInfo> costTypeInfo = new ArrayList<>();
        CostTypeInfo costTypeInfo1 = new CostTypeInfo();
        costTypeInfo1.setCostSubType("Cost1");
        costTypeInfo1.setCostSubTypeTxt("Cost1 Description");
        CostTypeInfo costTypeInfo2 = new CostTypeInfo();
        costTypeInfo2.setCostSubType("Cost2");
        costTypeInfo2.setCostSubTypeTxt("Cost2 Description");
        costTypeInfo.add(costTypeInfo1);
        costTypeInfo.add(costTypeInfo2);
        formCommonData.setCostTypeInfo(costTypeInfo);

        FlowFormData flowFormData = new FlowFormData();
        flowFormData.setCommData(JSONUtil.toJsonStr(formCommonData));

        List<FlowTaskInstance> taskHistoryList = new ArrayList<>();
        FlowTaskInstance taskHistory = FlowTaskInstance.builder()
                .completedBy("Alice")
                .createdAt(new Date())
                .taskNodeName("Approve1")
                .completedAt(new Date())
                .approveResult("Approved")
                .approveComments("Great job!")
                .build();
        taskHistoryList.add(taskHistory);

        // 测试逻辑
        when(flowInstService.getProcInstByIds(anyList())).thenReturn(flowInstances);
        when(flowFormDataService.getByBusinessId(anyString())).thenReturn(flowFormData);
        when(taskHistoryService.queryTaskHistory(anyString())).thenReturn(taskHistoryList);
        when(remoteFopWorkService.notifyFocApprove(anyList(), anyString())).thenReturn(new AjaxResult());

        AjaxResult result = flowTaskService.notifyFocApprove(taskResult);

        // 断言
        Assertions.assertNotNull(result);
//        Assertions.assertEquals(AjaxResult.success().get("code"), result.get("code"));

        // 验话方法是坦被调用
        verify(flowInstService).getProcInstByIds(anyList());
        verify(flowFormDataService).getByBusinessId(anyString());
        verify(taskHistoryService).queryTaskHistory(anyString());
        verify(remoteFopWorkService).notifyFocApprove(anyList(), anyString());
    }
}
