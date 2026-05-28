package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.vo.FlowCfgNodeInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhouming
 * @description 针对表【flow_cfg_node_info(流程节点信息表)】的数据库操作Service
 * @createDate 2024-09-23 16:59:50
 */
public interface FlowCfgNodeInfoService extends IService<FlowCfgNodeInfo> {

    /**
     * 根据FormId获取要节点信息配置
     *
     * @param formId 请求任务参数
     */
    List<FlowCfgNodeInfo> getNodeInfoByFormId(Integer formId);

    /**
     * @param formIds formId集合
     * @return 节点信息配置
     * @MethodName getNodeInfoByFormIds
     * @description 根据FormId获取要节点信息配置
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    List<FlowCfgNodeInfo> getNodeInfoByFormIds(List<Integer> formIds);

    /**
     * 根据nodeId获取要节点信息配置
     *
     * @param nodeId 请求任务参数
     */
    FlowCfgNodeInfo getNodeInfoByNodeId(String nodeId);

    /**
     * @param formId     表单ID
     * @param taskNodeId 节点编码
     * @return java.lang.String
     * @Description 根据formId和节点编码查询配置的提交前检查接口
     * @Author xinpu
     * @Date 2025-02-14 11:15
     */
    FlowCfgNodeInfoVo getNodeInfoByFormIdAndTaskNodeId(int formId, String taskNodeId);

    /**
     * 获取所有移动可以审批的节点信息
     *
     * @return: java.util.List<cn.wilmar.flowable.domain.FlowCfgNodeInfo>
     * @author: zhanliangliang
     * @time: 2026/2/9 10:55
     */
    List<FlowCfgNodeInfo> getMobileTaskNodes();
}
