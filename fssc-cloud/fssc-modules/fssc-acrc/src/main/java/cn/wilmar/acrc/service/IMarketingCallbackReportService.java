package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.marketing.MarketingCallbackMuleResponseDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackQueryDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackRecordDTO;

import java.util.List;

/**
 * @author codex
 * @date 2026/03/31
 */
public interface IMarketingCallbackReportService {

    /**
     * 分页查询营销回调报表
     *
     * @param query 查询参数
     * @return 分页结果
     */
    MarketingCallbackMuleResponseDTO queryPage(MarketingCallbackQueryDTO query);

    /**
     * 导出满足条件的全量数据
     *
     * @param query 查询条件
     * @return 全量数据
     */
    List<MarketingCallbackRecordDTO> queryAllForExport(MarketingCallbackQueryDTO query);
}

