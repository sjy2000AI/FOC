package cn.wilmar.flowable.mapper;

import cn.wilmar.flowable.domain.FlowNotice;
import cn.wilmar.flowable.domain.dto.FlowNoticeDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author zhouming
* @description 针对表【flow_notice(流程通知表)】的数据库操作Mapper
* @date 2024-09-28 17:13:52
* @Entity cn.wilmar.flowable.domain.FlowNotice
*/
public interface FlowNoticeMapper extends BaseMapper<FlowNotice> {

    /**
     * 流程通知查询
     *
     * @param queryVo 查询条件
     * @return: List<FlowNoticeDto>
     * @author: zhouming
     * @time: 2024年10月31日 16:23
     */
    List<FlowNoticeDto> queryNotification(FlowQueryVo queryVo);

    /**
     * 根据查询条件统计查询数量
     *
     * @param queryVo 查询条件
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/7/2 14:57
     */
    int countFlowNotice(FlowQueryVo queryVo);

}




