package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.mapper.FlowFormDataMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FlowFormDataServiceImpl的测试类
 * @date 2024/4/12 16:22
 */
public class FlowFormDataServiceImplTest {

    @Mock
    private FlowFormDataMapper flowFormDataMapper;
    @InjectMocks
    private FlowFormDataServiceImpl flowFormDataService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    public void testGetByFlowInstanceId() {
    }

    public void testGetByBusinessId() {
    }

    @Test
    public void testUpdateByBusinessId() {
    }

    @Test
    public void testGetDraft() {
        // Arrange
        String userName = "testUser";
        List<FlowFormData> mockFlowFormDataList = new ArrayList<>();
        // Add mock data to mockFlowFormDataList

        when(flowFormDataMapper.selectList(any())).thenReturn(mockFlowFormDataList);

        // Act
        List<FlowFormData> result = flowFormDataService.getDraft(null, null, null, null);

        // Assert
        Assertions.assertEquals(mockFlowFormDataList.size(), result.size());
    }

    @Test
    public void testDeleteDraft() {
        // Arrange
        String[] businessIds = {"id1", "id2", "id3"};
        LambdaUpdateWrapper<FlowFormData> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(FlowFormData::getBusinessId, Arrays.asList(businessIds));

        // Mock the behavior of the remove method
        when(flowFormDataMapper.delete(any())).thenReturn(businessIds.length);

        // Act
        boolean result = flowFormDataService.deleteDraft(businessIds);

        // Assert
        assertTrue(result);
    }
}
