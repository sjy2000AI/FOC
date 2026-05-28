package cn.wilmar.flowable.mapper;

import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhouming
 * @description 针对表【flow_instance】的数据库操作Mapper
 * @createDate 2024-03-24 15:34:19
 * @Entity cn.wilmar.flowable.domain.FlowInstance
 */
public interface FlowInstanceMapper extends BaseMapper<FlowInstance> {

    /**
     * 流程审批详情查询报表
     *
     * @param flowFormReportVo 查询条件
     * @return: List<FlowFormReportDto>
     * @author: zhanliangliang
     * @time: 2024/6/27 13:55
     */
    List<FlowFormReportDto> selectFlowFormReport(@Param("flowFormReportVo") FlowFormReportVo flowFormReportVo);

    /**
     * 根据查询条件统计查询数量
     *
     * @param flowFormReportVo 查询条件
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/7/2 14:57
     */
    int countFlowFormReportInfo(@Param("flowFormReportVo") FlowFormReportVo flowFormReportVo);
}




