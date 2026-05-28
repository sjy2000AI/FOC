package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.dto.CfgStacRefundMailRuleDto;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import cn.wilmar.acrc.mapper.CfgStacRefundMailRuleMapper;
import cn.wilmar.acrc.service.ICfgStacRepayDetailFieldsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: TODO
 * @date 2025/3/6 10:14
 */
class CfgStacRefundMailRuleServiceImplTest {

    @Mock
    private CfgStacRefundMailRuleMapper cfgStacRefundMailRuleMapper;

    @Mock
    private ICfgStacRepayDetailFieldsService cfgStacRepayDetailFieldsService;

    @InjectMocks
    private CfgStacRefundMailRuleServiceImpl cfgStacRefundMailRuleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetRuleList() {
        CfgStacRefundMailRuleVO cfgStacRefundMailRuleVo = new CfgStacRefundMailRuleVO();
        List<CfgStacRefundMailRule> expectedList = new ArrayList<>();
        when(cfgStacRefundMailRuleMapper.getRuleList(cfgStacRefundMailRuleVo)).thenReturn(expectedList);

        List<CfgStacRefundMailRuleDto> result = cfgStacRefundMailRuleService.getRuleList(cfgStacRefundMailRuleVo);

        assertEquals(expectedList, result);
        verify(cfgStacRefundMailRuleMapper, times(1)).getRuleList(cfgStacRefundMailRuleVo);
    }

    @Test
    void testGetRuleListWithMultipleRules() {
        CfgStacRefundMailRuleVO vo = new CfgStacRefundMailRuleVO();
        List expectedList = Arrays.asList(new CfgStacRefundMailRule(), new CfgStacRefundMailRule());
        when(cfgStacRefundMailRuleMapper.getRuleList(vo)).thenReturn(expectedList);
        List result = cfgStacRefundMailRuleService.getRuleList(vo);
        assertEquals(2, result.size());
        assertEquals(expectedList, result);
        verify(cfgStacRefundMailRuleMapper).getRuleList(vo);
    }

    @Test
    void testGetRuleListVerifyParameterPassing() {
        CfgStacRefundMailRuleVO vo = new CfgStacRefundMailRuleVO();
        vo.setRuleId("test-rule");
        List expectedList = new ArrayList
                ();
        when(cfgStacRefundMailRuleMapper.getRuleList(vo)).thenReturn(expectedList);
        cfgStacRefundMailRuleService.getRuleList(vo);
        ArgumentCaptor<CfgStacRefundMailRuleVO> captor = ArgumentCaptor.forClass(CfgStacRefundMailRuleVO.class);
        verify(cfgStacRefundMailRuleMapper).getRuleList(captor.capture());
        assertEquals("test-rule", captor.getValue().getRuleId());
    }

    @Test
    void testGetRuleListWithNullParameter() {
        when(cfgStacRefundMailRuleMapper.getRuleList(null)).thenReturn(Collections.emptyList());
        List result = cfgStacRefundMailRuleService.getRuleList(null);
        assertTrue(result.isEmpty());
        verify(cfgStacRefundMailRuleMapper).getRuleList(null);
    }
}

