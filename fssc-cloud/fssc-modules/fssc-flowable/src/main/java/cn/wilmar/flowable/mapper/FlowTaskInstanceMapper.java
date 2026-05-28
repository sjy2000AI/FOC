package cn.wilmar.flowable.mapper;

import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.domain.vo.MobileFilterVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author zhouming
 * @description 针对表【flow_task_instance】的数据库操作Mapper
 * @date 2024-04-02 18:18:09
 * @entity cn.wilmar.flowable.domain.FlowTaskInstance
 */
public interface FlowTaskInstanceMapper extends BaseMapper<FlowTaskInstance> {

    List<FlowFinishDto> selectFinishList(FlowQueryVo flowQueryVo);

    List<FlowFinishDto> selectMobileFinishList(MobileFilterVo filterVo);

}




