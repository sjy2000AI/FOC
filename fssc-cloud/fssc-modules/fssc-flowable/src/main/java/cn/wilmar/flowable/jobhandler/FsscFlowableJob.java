package cn.wilmar.flowable.jobhandler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.common.constant.WorkFlowAPIConstants;
import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.itportal.TaskNodeInfoVo;
import cn.wilmar.flowable.service.FlowCfgNodeInfoService;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.utils.SysConfigCacheUtil;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程引擎模块任务
 * @date 2026/2/9 15:43
 */
@Component
@Slf4j
public class FsscFlowableJob {

    private final FlowCfgNodeInfoService flowCfgNodeInfoService;

    private final HttpMuleService muleService;

    @Autowired
    public FsscFlowableJob(FlowCfgNodeInfoService flowCfgNodeInfoService, HttpMuleService muleService) {
        this.flowCfgNodeInfoService = flowCfgNodeInfoService;
        this.muleService = muleService;
    }

    @XxlJob("sendNodeInfoToITPortal")
    public void sendNodeInfoToITPortal() {
        String url = SysConfigCacheUtil.getCacheObject(WorkFlowAPIConstants.MULE_URL_NODE_INFO);
        if (StringUtils.isEmpty(url)) {
            XxlJobHelper.log("未配置mule接口地址！");
            return;
        }
        List<FlowCfgNodeInfo> taskNodes = flowCfgNodeInfoService.getMobileTaskNodes();
        if (CollUtil.isEmpty(taskNodes)) {
            XxlJobHelper.log("未获取到移动任务节点配置信息！");
            return;
        }
        XxlJobHelper.log("获取到{}个移动端任务节点配置信息！", taskNodes.size());
        //根据taskNodes构建List<TaskNodeInfoVo>
        List<TaskNodeInfoVo> taskNodeInfoVoList = taskNodes.stream().map(taskNode -> TaskNodeInfoVo.builder()
                .platform(MuleHeaderContants.SYS_FSSC3)
                .nodeId(taskNode.getTaskNodeId())
                .nodeName(taskNode.getTaskNodeName())
                .flowDefId(taskNode.getFlowDefId())
                .enableMobile(1)
                .build()).toList();
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_FSSC3);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_ITPORTAL);
        String response = muleService.doPost(url,
                JSONUtil.toJsonStr(taskNodeInfoVoList),
                header,
                "同步移动端任务节点信息至IT Portal",
                InterfaceType.ITPORTAL_SERVICE);
        if (StringUtils.isEmpty(response)) {
            XxlJobHelper.log("接口返回为空！");
        }
        R<?> result = JSONUtil.toBean(response, R.class);
        if (Boolean.TRUE.equals(R.isSuccess(result))) {
            XxlJobHelper.log("接口调用成功！");
        } else {
            XxlJobHelper.log("接口调用失败，错误信息：{}", result.getMsg());
        }
    }
}
