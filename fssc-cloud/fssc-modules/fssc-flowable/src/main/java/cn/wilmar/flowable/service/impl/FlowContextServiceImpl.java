package cn.wilmar.flowable.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FormContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.flowable.domain.FlowContext;
import cn.wilmar.flowable.service.IFlowContextService;
import cn.wilmar.flowable.mapper.FlowContextMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
* @author zhouming
* @description 针对表【flow_context(流程上下文)】的数据库操作Service实现
* @date 2024-07-16 17:37:29
*/
@Service
public class FlowContextServiceImpl extends ServiceImpl<FlowContextMapper, FlowContext>
    implements IFlowContextService {

    private final FlowContextMapper flowContextMapper;

    @Autowired
    public FlowContextServiceImpl(FlowContextMapper flowContextMapper) {
        this.flowContextMapper = flowContextMapper;
    }

    /**
     * @param instanceId 流程实例ID
     * @return 流程上下文数据
     * @MethodName selectInstanceById
     * @description 根据流程实例ID查询流程上下文数据
     * @author zhoum
     * @date 2024年7月16日 17:52
     */
    @Override
    public FormContext selectInstanceById(String instanceId) {
        //执行查询，并获取结果集中的第一个对象
        FlowContext flowContext = flowContextMapper.selectOne(new LambdaQueryWrapper<FlowContext>()
                .eq(FlowContext::getFlowInstanceId, instanceId));
        if(flowContext == null){
            return null;
        }

        return JSONUtil.toBean(flowContext.getContext(), FormContext.class);
    }

    @Override
    public boolean saveFlowContext(FormContext formContext) {
        if(formContext == null || StringUtils.isEmpty(formContext.getFlowInstanceId())){
            throw new ServiceException(MsgPoolCode.E_FLOW_CONTEXT_NULL.getMsg());
        }

        FlowContext flowContext = new FlowContext();
        flowContext.setFlowInstanceId(formContext.getFlowInstanceId());
        flowContext.setContext(JSONUtil.toJsonStr(formContext));
        return super.saveOrUpdate(flowContext);
    }

}




