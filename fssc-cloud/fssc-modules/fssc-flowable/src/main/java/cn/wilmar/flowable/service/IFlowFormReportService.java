package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情查询报表服务
 * @date 2024/6/28 17:06
 */
public interface IFlowFormReportService {

    /**
     * 流程审批详情查询报表
     *
     * @param flowFormReportVo 查询条件
     * @return: List<FlowFormReportDto>
     * @author: zhanliangliang
     * @time: 2024/6/27 13:55
     */
    List<FlowFormReportDto> getFlowFormReportInfo(FlowFormReportVo flowFormReportVo);

    /**
     * 根据查询条件统计数量
     *
     * @param flowFormReportVo 查询条件
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/7/2 14:55
     */
    int countFlowFormReportInfo(FlowFormReportVo flowFormReportVo);
}
