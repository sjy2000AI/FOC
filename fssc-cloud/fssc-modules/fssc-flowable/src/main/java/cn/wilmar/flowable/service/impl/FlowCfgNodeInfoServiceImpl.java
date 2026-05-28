package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.vo.FlowCfgNodeInfoVo;
import cn.wilmar.flowable.mapper.FlowCfgNodeInfoMapper;
import cn.wilmar.flowable.service.FlowCfgNodeInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhouming
 * @description 针对表【flow_cfg_node_info(流程节点信息表)】的数据库操作Service实现
 * @date 2024-09-23 16:59:50
 */
@Service
public class FlowCfgNodeInfoServiceImpl extends ServiceImpl<FlowCfgNodeInfoMapper, FlowCfgNodeInfo>
        implements FlowCfgNodeInfoService {

    private final FlowCfgNodeInfoMapper flowCfgNodeInfoMapper;

    public FlowCfgNodeInfoServiceImpl(FlowCfgNodeInfoMapper flowCfgNodeInfoMapper) {
        this.flowCfgNodeInfoMapper = flowCfgNodeInfoMapper;
    }

    /**
     * 根据FormId获取要节点信息配置
     *
     * @param formId 单据id
     */
    @Slave
    @Override
    public List<FlowCfgNodeInfo> getNodeInfoByFormId(Integer formId) {
        LambdaQueryWrapper<FlowCfgNodeInfo> queryWrapper = new LambdaQueryWrapper<>();
        //单据号
        queryWrapper.eq(FlowCfgNodeInfo::getFormId, formId);
        return list(queryWrapper);
    }

    /**
     * @param formIds formId集合
     * @return 节点信息配置
     * @MethodName getNodeInfoByFormIds
     * @description 根据FormId获取要节点信息配置
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    @Slave
    @Override
    public List<FlowCfgNodeInfo> getNodeInfoByFormIds(List<Integer> formIds) {
        if (CollectionUtils.isEmpty(formIds)) {
            return new ArrayList<>();
        }

        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<Integer>> partition = ListUtil.partition(formIds, 1000);
        // 创建LambdaQueryWrapper对象
        LambdaQueryWrapper<FlowCfgNodeInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o -> partition.forEach(sublist -> o.or().in(FlowCfgNodeInfo::getFormId, sublist)));
        // 执行查询
        return flowCfgNodeInfoMapper.selectList(queryWrapper);
    }

    /**
     * 根据nodeId获取要节点信息配置
     *
     * @param nodeId 请求任务参数
     */
    @Slave
    @Override
    public FlowCfgNodeInfo getNodeInfoByNodeId(String nodeId) {
        if (StringUtils.isEmpty(nodeId)) {
            return null;
        }

        LambdaQueryWrapper<FlowCfgNodeInfo> queryWrapper = new LambdaQueryWrapper<>();
        //单据号
        queryWrapper.eq(FlowCfgNodeInfo::getTaskNodeId, nodeId);
        List<FlowCfgNodeInfo> cfgNodeInfos = list(queryWrapper);
        if (CollectionUtils.isEmpty(cfgNodeInfos)) {
            return null;
        }

        return cfgNodeInfos.getFirst();
    }

    @Slave
    @Override
    public FlowCfgNodeInfoVo getNodeInfoByFormIdAndTaskNodeId(int formId, String taskNodeId) {
        if (StringUtils.isEmpty(taskNodeId)) {
            return null;
        }
        List<FlowCfgNodeInfo> cfgData = list(new LambdaQueryWrapper<FlowCfgNodeInfo>()
                .eq(FlowCfgNodeInfo::getFormId, formId)
                .eq(FlowCfgNodeInfo::getTaskNodeId, taskNodeId));
        if (CollectionUtils.isEmpty(cfgData)) {
            return null;
        }
        FlowCfgNodeInfo nodeInfo = cfgData.getFirst();
        FlowCfgNodeInfoVo nodeInfoVo = new FlowCfgNodeInfoVo();
        BeanUtils.copyProperties(nodeInfo, nodeInfoVo);
        nodeInfoVo.setMobile(CommonConstants.YES_FLAG.equals(nodeInfo.getIsMobile()));
        return nodeInfoVo;
    }

    @Slave
    @Override
    public List<FlowCfgNodeInfo> getMobileTaskNodes() {
        return this.lambdaQuery()
                .eq(FlowCfgNodeInfo::getIsMobile, CommonConstants.YES_FLAG)
                .list();
    }

}
