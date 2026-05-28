package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.dto.AcrcBatchData;
import cn.wilmar.acrc.service.IAcrcBatchBizLogicService;
import cn.wilmar.acrc.service.IAcrcCustDataService;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormDiscountFeeService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataDeleService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcFormSettlementDataService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账模块报表服务测试类
 * @date 2024/4/26 10:36
 */
public class AcrcRptServiceTest {

    @Test
    public void testListAcrcBatchData() {
        // 创建模拟数据
        Map<String, MultiVauleFilterVo> filter = new HashMap<>();
        // 添加过滤条件
        filter.put("condition1", new MultiVauleFilterVo());
        filter.put("condition2", new MultiVauleFilterVo());

        // 创建Mock对象
        IAcrcFormBatchHeadService mockFormBatchHeadService = mock(AcrcFormBatchHeadServiceImpl.class);
        IAcrcFormSapDataService mockFormSapDataService = mock(AcrcFormSapDataServiceImpl.class);
        IAcrcFormMarketDataService mockFormMarketDataService = mock(AcrcFormMarketDataServiceImpl.class);
        IAcrcMdmService mockMdmService = mock(AcrcMdmServiceImpl.class);
        ThreadPoolTaskExecutor acrcTaskExecutor = mock(ThreadPoolTaskExecutor.class);
        IAcrcCustDataService mockCustDataService = mock(AcrcCustDataServiceImpl.class);
        IAcrcFormMarketDataDeleService mockFormMarketDataDeleService = mock(AcrcFormMarketDataDeleServiceImpl.class);
        IAcrcFormSettlementDataService mockFormSettlementDataService = mock(AcrcFormSettlementDataServiceImpl.class);
        IAcrcFormDiscountFeeService mockFormDiscountFeeService = mock(AcrcFormDiscountFeeServiceImpl.class);
        IAcrcBatchBizLogicService mockBizLogicService = mock(AcrcBatchBizLogicServiceImpl.class);
        IAcrcFormRuleService mockAcrcFormRuleService = mock(AcrcFormRuleServiceImpl.class);

        // 注入Mock对象
        AcrcRptServiceImpl acrcRptService = new AcrcRptServiceImpl(mockFormBatchHeadService, mockFormSapDataService,
                mockFormMarketDataService, mockMdmService, acrcTaskExecutor, mockCustDataService,
                mockFormMarketDataDeleService, mockFormSettlementDataService, mockFormDiscountFeeService, mockBizLogicService,
                mockAcrcFormRuleService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormBatchHeadService", mockFormBatchHeadService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormSapDataService", mockFormSapDataService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormMarketDataService", mockFormMarketDataService);
        ReflectionTestUtils.setField(acrcRptService, "mdmService", mockMdmService);
        ReflectionTestUtils.setField(acrcRptService, "acrcTaskExecutor", acrcTaskExecutor);
        ReflectionTestUtils.setField(acrcRptService, "custDataService", mockCustDataService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormMarketDataDeleService", mockFormMarketDataDeleService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormSettlementDataService", mockFormSettlementDataService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormDiscountFeeService", mockFormDiscountFeeService);
        ReflectionTestUtils.setField(acrcRptService, "batchBizLogicService", mockBizLogicService);
        ReflectionTestUtils.setField(acrcRptService, "acrcFormRuleService", mockAcrcFormRuleService);

        // 模拟返回数据
        List<AcrcFormBatchHead> mockBatchHeadList = new ArrayList<>();
        AcrcFormBatchHead batchHead1 = new AcrcFormBatchHead();
        batchHead1.setBatchNo("batch1");
        AcrcFormBatchHead batchHead2 = new AcrcFormBatchHead();
        batchHead2.setBatchNo("batch2");
        mockBatchHeadList.add(batchHead1);
        mockBatchHeadList.add(batchHead2);

        when(mockFormBatchHeadService.list(any(LambdaQueryWrapper.class))).thenReturn(mockBatchHeadList);

        List<AcrcFormSapData> mockFormSapDataList = new ArrayList<>();
        AcrcFormSapData sapData1 = new AcrcFormSapData();
        sapData1.setBatchNo("batch1");
        AcrcFormSapData sapData2 = new AcrcFormSapData();
        sapData2.setBatchNo("batch2");
        mockFormSapDataList.add(sapData1);
        mockFormSapDataList.add(sapData2);

        when(mockFormSapDataService.list(any(LambdaQueryWrapper.class))).thenReturn(mockFormSapDataList);

        List<AcrcFormMarketData> mockFormMarketDataList = new ArrayList<>();
        AcrcFormMarketData marketData1 = new AcrcFormMarketData();
        marketData1.setBatchNo("batch1");
        AcrcFormMarketData marketData2 = new AcrcFormMarketData();
        marketData2.setBatchNo("batch2");
        mockFormMarketDataList.add(marketData1);
        mockFormMarketDataList.add(marketData2);

        when(mockFormMarketDataService.list(any(LambdaQueryWrapper.class))).thenReturn(mockFormMarketDataList);

        // 执行测试方法
        AcrcBatchData result = acrcRptService.listAcrcBatchData(filter);

        // 验证返回结果
        Assertions.assertNotNull(result);

        // 验证是否调用了Mock对象的方法
        verify(mockFormBatchHeadService).list(any(LambdaQueryWrapper.class));
        verify(mockFormSapDataService).list(any(LambdaQueryWrapper.class));
        verify(mockFormMarketDataService).list(any(LambdaQueryWrapper.class));
    }
}
