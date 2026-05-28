package cn.wilmar.flowable.mapper;

import cn.wilmar.flowable.domain.FlowFormDef;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @author zhouming
 * @description 针对表【flow_form_def】的数据库操作Mapper
 * @createDate 2024-03-17 16:57:40
 * @Entity cn.wilmar.flowable.domain.FlowFormDef
 */
public interface FlowFormDefMapper extends BaseMapper<FlowFormDef> {

    java.lang.Integer getMaxDefId();

}




