package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcFormGrossProfitLog;
import cn.wilmar.acrc.mapper.AcrcFormGrossProfitLogMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AcrcFormGrossProfitLogServiceImpl 单元测试类
 * @date 2025/8/19 15:38
 */
@ExtendWith(MockitoExtension.class)
class AcrcFormGrossProfitLogServiceImplTest {

    @Spy
    private AcrcFormGrossProfitLogServiceImpl acrcFormGrossProfitLogService;

    private LambdaUpdateWrapper<AcrcFormGrossProfitLog> lambdaUpdateWrapper;
    private AcrcFormGrossProfitLogMapper mockMapper;

    @BeforeEach
    void setUp() {
        // 创建 LambdaUpdateWrapper 的 mock 对象
        lambdaUpdateWrapper = Mockito.mock(LambdaUpdateWrapper.class);

        // 当调用 lambdaUpdate() 时返回 mock 的 wrapper
        Mockito.doReturn(lambdaUpdateWrapper)
                .when(acrcFormGrossProfitLogService)
                .lambdaUpdate();

        // 设置链式调用的返回值（返回自身）
        when(lambdaUpdateWrapper.set(Mockito.any(), any())).thenReturn(lambdaUpdateWrapper);
        when(lambdaUpdateWrapper.eq(Mockito.any(), any())).thenReturn(lambdaUpdateWrapper);

        // 创建Mapper的Mock对象
        mockMapper = Mockito.mock(AcrcFormGrossProfitLogMapper.class);

        // 注入Mock的Mapper
        when(acrcFormGrossProfitLogService.getBaseMapper()).thenReturn(mockMapper);
    }

    /**
     * 测试 deleteByBatchNo 方法 - 更新成功
     */
    @Test
    void testDeleteByBatchNo_Success() {
        // Arrange: 模拟 update 返回 true
        String batchNo = "BATCH123";

        // Act: 调用被测方法
        boolean result = acrcFormGrossProfitLogService.deleteByBatchNo(batchNo);

        // Assert: 验证返回值和交互
        assertTrue(result, "应返回 true 表示更新成功");

        // 验证 set 方法被正确调用
        Mockito.verify(lambdaUpdateWrapper).set(
                eq(AcrcFormGrossProfitLog::getStatus),
                eq(CommonConstants.DELETED)
        );

        // 验证 eq 方法被正确调用
        Mockito.verify(lambdaUpdateWrapper).eq(
                eq(AcrcFormGrossProfitLog::getBatchNo),
                eq(batchNo)
        );
    }

    /**
     * 测试 deleteByBatchNo 方法 - 更新失败
     */
    @Test
    void testDeleteByBatchNo_Failure() {
        // Arrange: 模拟 update 返回 false
        String batchNo = "BATCH456";

        // Act: 调用被测方法
        boolean result = acrcFormGrossProfitLogService.deleteByBatchNo(batchNo);

        // Assert: 验证返回值和交互
        assertFalse(result, "应返回 false 表示更新失败");

        // 验证 set 方法被正确调用
        Mockito.verify(lambdaUpdateWrapper).set(
                eq(AcrcFormGrossProfitLog::getStatus),
                eq(CommonConstants.DELETED)
        );

        // 验证 eq 方法被正确调用
        Mockito.verify(lambdaUpdateWrapper).eq(
                eq(AcrcFormGrossProfitLog::getBatchNo),
                eq(batchNo)
        );
    }

    @Test
    void saveOrUpdateByUk_returnsTrueWhenSaveOrUpdateSucceeds() {
        // Arrange: 准备测试数据和Mock行为
        AcrcFormGrossProfitLog entity = new AcrcFormGrossProfitLog();
        when(mockMapper.saveOrUpdate(entity)).thenReturn(true);

        // Act: 调用被测方法
        boolean result = acrcFormGrossProfitLogService.saveOrUpdateByUk(entity);

        // Assert: 验证返回值和交互
        assertTrue(result, "应返回 true 表示操作成功");
        verify(mockMapper, times(1)).saveOrUpdate(entity);
    }

    /**
     * 测试 saveOrUpdateByUk 方法 - 操作失败
     */
    @Test
    void saveOrUpdateByUk_returnsFalseWhenSaveOrUpdateFails() {
        // Arrange: 准备测试数据和Mock行为
        AcrcFormGrossProfitLog entity = new AcrcFormGrossProfitLog();
        when(mockMapper.saveOrUpdate(entity)).thenReturn(false);

        // Act: 调用被测方法
        boolean result = acrcFormGrossProfitLogService.saveOrUpdateByUk(entity);

        // Assert: 验证返回值和交互
        assertFalse(result, "应返回 false 表示操作失败");
        verify(mockMapper, times(1)).saveOrUpdate(entity);
    }

    @Test
    void testSumGrossProfit_NormalCase() {
        // Arrange
        AcrcFormGrossProfitLog entity = createTestEntity();
        BigDecimal expected = BigDecimal.valueOf(1000.50);
        when(mockMapper.sumGrossProfit(entity)).thenReturn(expected);

        // Act
        BigDecimal result = acrcFormGrossProfitLogService.sumGrossProfit(entity);

        // Assert
        assertNotNull(result);
        assertEquals(expected, result);
        verify(mockMapper, times(1)).sumGrossProfit(entity);
    }

    /**
     * TC002: 测试空结果返回null
     */
    @Test
    void testSumGrossProfit_NullResult() {
        // Arrange
        AcrcFormGrossProfitLog entity = createTestEntity();
        when(mockMapper.sumGrossProfit(entity)).thenReturn(null);

        // Act
        BigDecimal result = acrcFormGrossProfitLogService.sumGrossProfit(entity);

        // Assert
        assertNull(result);
        verify(mockMapper, times(1)).sumGrossProfit(entity);
    }

    /**
     * TC003: 测试极大值返回
     */
    @Test
    void testSumGrossProfit_BoundaryMaxValue() {
        // Arrange
        AcrcFormGrossProfitLog entity = createTestEntity();
        BigDecimal expected = new BigDecimal("1.7976931348623157E+308");
        when(mockMapper.sumGrossProfit(entity)).thenReturn(expected);

        // Act
        BigDecimal result = acrcFormGrossProfitLogService.sumGrossProfit(entity);

        // Assert
        assertEquals(expected, result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
        verify(mockMapper, times(1)).sumGrossProfit(entity);
    }

    /**
     * TC004: 测试负值返回
     */
    @Test
    void testSumGrossProfit_NegativeValue() {
        // Arrange
        AcrcFormGrossProfitLog entity = createTestEntity();
        BigDecimal expected = BigDecimal.valueOf(-500.25);
        when(mockMapper.sumGrossProfit(entity)).thenReturn(expected);

        // Act
        BigDecimal result = acrcFormGrossProfitLogService.sumGrossProfit(entity);

        // Assert
        assertNotNull(result);
        assertEquals(expected, result);
        assertTrue(result.compareTo(BigDecimal.ZERO) < 0);
        verify(mockMapper, times(1)).sumGrossProfit(entity);
    }

    /**
     * 创建测试用实体对象
     *
     * @return 测试实体
     */
    private AcrcFormGrossProfitLog createTestEntity() {
        AcrcFormGrossProfitLog entity = new AcrcFormGrossProfitLog();
        entity.setBatchNo("TEST_BATCH_001");
        entity.setCompanyCode("COMP_001");
        entity.setProductGroup("PG_001");
        entity.setCreateTime(new Date());
        return entity;
    }
}
