package cn.wilmar.acrc.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.AcrcMarketGrossProfit;
import cn.wilmar.acrc.domain.DataApiResponse;
import cn.wilmar.acrc.domain.vo.AcrcMarketGrossProfitVO;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 测试类
 * @date 2025/6/24 15:28
 */
class AcrcMarketGrossProfitServiceImplTest {

    @InjectMocks
    private AcrcMarketGrossProfitServiceImpl acrcMarketGrossProfitService;

    @Mock
    private RedisService redisService;

    @Mock
    private HttpMuleService httpMuleService;

    private AcrcMarketGrossProfitVO testVO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testVO = new AcrcMarketGrossProfitVO();
        testVO.setYearMonth("202301");
    }

    @Test
    void testGetAcrcMarketGrossProfits_NormalCase() {
        // 准备测试数据
        String mockUrl = "http://test.url";
        when(redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY +
                AcrcMuleRequestUriConstant.MULE_URL_ACRC_MARKET_GROSS_PROFIT))
                .thenReturn(mockUrl);

        // 构造分页响应
        DataApiResponse<AcrcMarketGrossProfit> response1 = createMockResponse(1000);
        DataApiResponse<AcrcMarketGrossProfit> response2 = createMockResponse(500);
        DataApiResponse<AcrcMarketGrossProfit> response3 = createMockResponse(0);

        when(httpMuleService.doGet(anyString(), anyMap(), anyMap(),
                eq(MuleServiceNameAcrcEnum.DP_MARKET_GROSS_PROFIT.getServiceDescription()),
                eq(InterfaceType.DP_MDM)))
                .thenReturn(JSONUtil.toJsonStr(response1))
                .thenReturn(JSONUtil.toJsonStr(response2))
                .thenReturn(JSONUtil.toJsonStr(response3));

        // 执行测试
        acrcMarketGrossProfitService.getAcrcMarketGrossProfits(testVO);

        // 验证结果
        verify(httpMuleService, times(3)).doGet(anyString(), anyMap(), anyMap(), anyString(), any(InterfaceType.class));
    }

    @Test
    void testGetAcrcMarketGrossProfits_EmptyFirstPage() {
        // 准备测试数据
        String mockUrl = "http://test.url";
        when(redisService.getCacheObject(anyString())).thenReturn(mockUrl);

        DataApiResponse<AcrcMarketGrossProfit> emptyResponse = new DataApiResponse<>();
        emptyResponse.setData(new ArrayList<>());

        when(httpMuleService.doGet(anyString(), anyMap(), anyMap(), anyString(), any(InterfaceType.class)))
                .thenReturn(JSONUtil.toJsonStr(emptyResponse));

        // 执行测试
        acrcMarketGrossProfitService.getAcrcMarketGrossProfits(testVO);

        // 验证结果
        verify(httpMuleService).doGet(anyString(), anyMap(), anyMap(), anyString(), any(InterfaceType.class));
    }

    @Test
    void testGetAcrcMarketGrossProfits_ExceptionHandling() {
        // 准备测试数据
        String mockUrl = "http://test.url";
        when(redisService.getCacheObject(anyString())).thenReturn(mockUrl);
        when(httpMuleService.doGet(anyString(), anyMap(), anyMap(), anyString(), any(InterfaceType.class)))
                .thenThrow(new RuntimeException("Network error"));

        // 执行测试并验证异常
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            acrcMarketGrossProfitService.getAcrcMarketGrossProfits(testVO);
        });

        // 验证异常信息
        assertTrue(exception.getMessage().contains("营销毛利数据同步失败"));
    }

    /**
     * 创建模拟响应数据
     */
    private DataApiResponse<AcrcMarketGrossProfit> createMockResponse(int dataSize) {
        DataApiResponse<AcrcMarketGrossProfit> response = new DataApiResponse<>();
        List<AcrcMarketGrossProfit> dataList = new ArrayList<>();

        // 构造指定数量的测试数据
        for (int i = 0; i < dataSize; i++) {
            AcrcMarketGrossProfit profit = new AcrcMarketGrossProfit();
            profit.setId((long) i);
            profit.setYearMonth("202301");
            dataList.add(profit);
        }

        response.setData(dataList);
        response.setPageNo(1);
        response.setPageSize(1000);
        response.setTotal(dataSize);

        return response;
    }
}
