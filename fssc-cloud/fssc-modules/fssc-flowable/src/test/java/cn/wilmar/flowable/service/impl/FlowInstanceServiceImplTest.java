package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import cn.wilmar.flowable.mapper.FlowInstanceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程实例service测试类
 * @date 2024/6/27 16:17
 */
@ExtendWith(MockitoExtension.class)
class FlowInstanceServiceImplTest {

    @Mock
    private FlowInstanceMapper flowInstanceMapper;

    @InjectMocks
    private FlowFormReportServiceImpl flowFormReportService;

    private FlowFormReportVo flowFormReportVo;
    private List<FlowFormReportDto> expectedResults;

    @BeforeEach
    void setUp() {
        flowFormReportVo = new FlowFormReportVo();
        expectedResults = Arrays.asList(new FlowFormReportDto(), new FlowFormReportDto());
    }

    @Test
    void testGetFlowFormReportInfoReturnsExpectedResults() {
        when(flowInstanceMapper.selectFlowFormReport(flowFormReportVo)).thenReturn(expectedResults);
        List<FlowFormReportDto> actualResults = flowFormReportService.getFlowFormReportInfo(flowFormReportVo);
        assertEquals(expectedResults, actualResults);
    }

    @Test
    void testGetFlowFormReportInfoReturnsEmptyList() {
        when(flowInstanceMapper.selectFlowFormReport(flowFormReportVo)).thenReturn(Collections.emptyList());
        List<FlowFormReportDto> actualResults = flowFormReportService.getFlowFormReportInfo(flowFormReportVo);
        assertEquals(Collections.emptyList(), actualResults);
    }
}
