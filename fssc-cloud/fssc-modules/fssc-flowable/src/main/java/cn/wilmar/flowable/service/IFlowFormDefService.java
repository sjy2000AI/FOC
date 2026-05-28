package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FlowFormDef;
import cn.wilmar.flowable.domain.vo.FlowFormDefVo;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @description 针对表【flow_form_def】的数据库操作Service
 * @date 2024-03-17 16:57:40
 */
public interface IFlowFormDefService {

    boolean add(FlowFormDefVo flowFormDefVo);

    boolean update(FlowFormDefVo flowFormDefVo);

    boolean batchUpdate(List<FlowFormDefVo> flowFormDefVos);

    /**
     * 流程定义列表
     *
     * @param filters 查询参数
     * @return 流程定义分页列表数据
     */
    List<FlowFormDef> list(Map<String, MultiVauleFilterVo> filters);

    /**
     * 删除流程单据定义
     *
     * @param defId 单据流程ID flow_form_def 表中 def_id值
     */
    boolean delete(String defId);

    boolean deleteByIds(String[] ids);

    FlowFormDef queryFlow(Integer formId, String orgId);

}
