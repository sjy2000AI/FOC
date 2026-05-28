package cn.wilmar.flowable.controller;

import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import cn.wilmar.flowable.service.IFlowFormReportService;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情报表controller测试类
 * @date 2024/6/27 17:27
 */
@ExtendWith(MockitoExtension.class)
class FlowFormReportControllerTest {

    @InjectMocks
    private FlowFormReportController flowFormReportController;

    @Mock
    private IFlowFormReportService flowFormReportService;
    @Mock
    private RemoteMdmSapBukrsService remoteMdmSapBukrsService;

    private RedisService redisService;
    private FlowFormReportVo flowFormReportVo;
    private List<FlowFormReportDto> flowFormReportDtoList;

    @BeforeEach
    void setUp() {
        flowFormReportVo = new FlowFormReportVo();
        flowFormReportDtoList = new ArrayList<>();

        FlowFormReportDto dto = new FlowFormReportDto();
        dto.setBukrs("SD");
        dto.setStatus("0");
        dto.setCompletedTime(new Date());
        dto.setCreateTime(new Date());
        BigDecimal duration = new BigDecimal(1); // 1 minute
        dto.setApproveDuration(duration);

        FormCommonData commData = new FormCommonData();
        dto.setCommData(JSON.toJSONString(commData));

        flowFormReportDtoList.add(dto);
    }

    @Test
    void testList() {
        // Setup
        when(flowFormReportService.getFlowFormReportInfo(flowFormReportVo)).thenReturn(flowFormReportDtoList);

        // Execution
        flowFormReportController = new FlowFormReportController(flowFormReportService);
        TableDataInfo<FlowFormReportDto> result = flowFormReportController.list(flowFormReportVo);

        assertEquals(flowFormReportDtoList.size(), result.getRows().size());
        FlowFormReportDto resultDto = result.getRows().get(0);
        assertEquals("1000", resultDto.getBukrs());
        assertEquals("0", resultDto.getStatus());
        assertEquals(1, resultDto.getApproveDuration().intValue());
    }
}
