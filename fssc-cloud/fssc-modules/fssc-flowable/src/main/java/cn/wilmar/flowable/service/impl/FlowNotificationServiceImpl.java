package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult.CurrentOperatorNodeInfoDTO;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult.NextOperatorNodeInfosDTO;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.common.enums.OaApprovalResult;
import cn.wilmar.flowable.config.properties.FlowProperties;
import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.FlowNotice;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.dto.FlowNoticeDto;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.domain.vo.FlowTodoVo;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.mapper.FlowNoticeMapper;
import cn.wilmar.flowable.service.*;
import cn.wilmar.flowable.util.CacheHelper;
import cn.wilmar.flowable.util.FlowUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysDictData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @description 消息通知服务实现
 * @author zhouming
 * @date 2021-04-03 14:42
 */
@Service
@Slf4j
public class FlowNotificationServiceImpl extends ServiceImpl<FlowNoticeMapper, FlowNotice>
        implements IFlowNotificationService {

    private final FlowServiceFactory flowServiceFactory;

    private final FlowNoticeMapper flowNoticeMapper;

    private final IFlowInstanceService flowInstService;

    private final IWeiXinService weiXinService;

    private final FlowProperties flowProperties;

    private final FlowCfgNodeInfoService flowCfgNodeInfoService;

    @Autowired
    public FlowNotificationServiceImpl(FlowServiceFactory flowServiceFactory, FlowNoticeMapper flowNoticeMapper, IFlowInstanceService flowInstService, IWeiXinService weiXinService, FlowProperties flowProperties, FlowCfgNodeInfoService flowCfgNodeInfoService) {
        this.flowServiceFactory = flowServiceFactory;
        this.flowNoticeMapper = flowNoticeMapper;
        this.flowInstService = flowInstService;
        this.weiXinService = weiXinService;
        this.flowProperties = flowProperties;
        this.flowCfgNodeInfoService = flowCfgNodeInfoService;
    }

    /**
     * 发送消息通知
     *
     * @param taskResult OA广播的参数
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    @Override
    @Transactional(rollbackFor = {Exception.class})
    public boolean saveNotifyAndSendMessage(FlowTaskResult taskResult) {
        //获取抄送人, 生成我的通知数据
        boolean saveNotifyRes = saveNotification(taskResult);
        if(!saveNotifyRes){
            return false;
        }

        //推送企业微信消息
        boolean sendMsgRes = sendMessage(taskResult);
        if(!sendMsgRes){
            //推送企业微信消息失败, 我的通知数据也要回滚
            throw new ServiceException(MsgPoolCode.E_SEND_WX_MESSAGE.getMsg());
        }

        return true;
    }

    /**
     * 发送消息通知
     * @param taskResult OA广播的参数
     * @return boolean true-推送成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    @Override
    public boolean sendMessage(FlowTaskResult taskResult) {
        if(taskResult == null){
            return true;
        }

        //流程号
        String requestId = taskResult.getOaRequestId();
        FlowInstance flowInstance = flowInstService.getInstanceByFlowId(requestId);
        if(flowInstance == null){
            return false;
        }

        CurrentOperatorNodeInfoDTO currentOperator = taskResult.getCurrentOperatorNodeInfo();
        //当前审批操作
        String action = currentOperator.getAction();
        if(StringUtils.isEmpty(action)){
            return true;
        }

        //用户Service
        RemoteUserService userService = flowServiceFactory.getRemoteUserService();
        //申请人
        String applicant = flowInstance.getApplicant();
        String applicantTxt = flowInstance.getApplicantTxt();
        //流程描述
        String flowDisplayName = flowInstance.getFlowDisplayName();
        //单据号
        String businessId = flowInstance.getBusinessId();
        //流程发起时间
        String createTime = DateUtil.formatDateTime(flowInstance.getCreateTime());
        //审批完成通知
        if(OaApprovalResult.FINISH.getCode().equals(action)){
            //后台账号发起流程不推送微信通知
            boolean isBackendAccount = FlowUtils.isBackendAccount(flowServiceFactory.getRedisService(), applicant);
            if(isBackendAccount){
                return true;
            }

            String wxUserId = FlowUtils.getWxUserIdByAd(userService, applicant);
            String content = MsgPoolCode.MSG_CONTENT_CC_APPL.getMsg(createTime, flowDisplayName,
                    businessId);
            return weiXinService.sendText(wxUserId, content);
        }

        List<NextOperatorNodeInfosDTO> nextOperators = taskResult.getNextOperatorNodeInfos();
        if(CollectionUtils.isEmpty(nextOperators)){
            return true;
        }

        boolean finalResult = false;
        for (NextOperatorNodeInfosDTO nextOperator : nextOperators) {
            String wxUserId = FlowUtils.getWxUserIdByAd(userService, nextOperator.getAd());
            String encodeData = generateFormDetailParam(flowInstance, nextOperator);
            //是否支持移动审批
            FlowCfgNodeInfo cfgNodeInfo = flowCfgNodeInfoService.getNodeInfoByNodeId(nextOperator.getNextNodeId());
            boolean isMobile = cfgNodeInfo != null && CommonConstants.YES_FLAG.equals(cfgNodeInfo.getIsMobile());
            if(OaApprovalResult.APPROVE.getCode().equals(action)){
                //审核通过，代办
                MsgPoolCode msgPoolCode = isMobile ? MsgPoolCode.MSG_CONTENT_APPR_WX : MsgPoolCode.MSG_CONTENT_APPR_WITHOUT_WX;
                String content = msgPoolCode.getMsg(applicantTxt, flowDisplayName, businessId);
                if(isMobile){
                    String formLink = StringUtils.format(flowProperties.getFormDetailUrl(), encodeData, true);
                    boolean sendTextCard = weiXinService.sendTextCard(wxUserId, formLink, content);
                    if(sendTextCard){
                        finalResult = true;
                    }
                }else{
                    // 有一个成功就算成功 zhoum 2025年11月5日 14:39 zhoum
                    boolean sendText = weiXinService.sendText(wxUserId, content);
                    if(sendText){
                        finalResult = true;
                    }
                }

            }else if(OaApprovalResult.CANCEL.getCode().equals(action) || OaApprovalResult.REJECT.getCode().equals(action)){
                //驳回通知(OA驳回到申请人是 cancel，非申请人是 reject)
                return weiXinService.sendText(wxUserId, MsgPoolCode.MSG_CONTENT_REJECT.getMsg(flowDisplayName,
                        businessId));
            }
        }

        return finalResult;
    }

    /**
     * 保存通知表，可以在我的通知中进行查询
     *
     * @param taskResult OA广播的参数
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    @Override
    @Transactional(rollbackFor = {Exception.class})
    public boolean saveNotification(FlowTaskResult taskResult) {
        List<NextOperatorNodeInfosDTO> nextCCNodeInfos = taskResult.getNextCCOperatorNodeInfos();
        if(CollUtil.isEmpty(nextCCNodeInfos)){
            return true;
        }

        //流程号
        String flowInstanceId = taskResult.getOaRequestId();
        //提交轮次
        Integer submitRound = flowInstService.getSubmitRound(flowInstanceId);
        //通知列表
        List<FlowNotice> noticeList = new ArrayList<>();
        //通知节点任务历史
        List<FlowTaskInstance> noticeTasklist = new ArrayList<>();
        for (NextOperatorNodeInfosDTO nextOperatorNode : nextCCNodeInfos) {
            String adAccount = nextOperatorNode.getAd();
            if(StringUtils.isEmpty(adAccount)){
                continue;
            }

            //OA账号存在大写的情况，如：WangSiwei
            adAccount = adAccount.toLowerCase();
            //OA通知节点使用自动处理节点，会配置auto; 过滤此账号
            RedisService redisService = flowServiceFactory.getRedisService();
            String oaAutoAccount = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + FlowConstant.OA_AUTO_NODE_ACCOUNT);
            if(adAccount.equals(oaAutoAccount)){
                continue;
            }

            FlowNotice flowNotice = new FlowNotice();
            flowNotice.setFlowInstanceId(flowInstanceId);
            flowNotice.setTaskNodeId(nextOperatorNode.getNextNodeId());
            flowNotice.setTaskNodeName(nextOperatorNode.getNextNode());
            flowNotice.setSubmitRound(submitRound);
            flowNotice.setCreateBy(adAccount);
            flowNotice.setCreateByTxt(nextOperatorNode.getName());
            noticeList.add(flowNotice);
            //增加通知节点流程审批记录
            noticeTasklist.add(FlowUtils.buildNoticeHisTask(flowNotice));
        }

        //保存通知节点任务历史
        ITaskHistoryService taskHisService = flowServiceFactory.getTaskHistoryService();
        boolean addTaskRes = taskHisService.saveOrUpdateBatch(noticeTasklist);
        if(!addTaskRes){
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        //保存通知节点表
        return saveBatch(noticeList);
    }

    @Override
    public List<FlowNoticeDto> queryNotification(FlowQueryVo queryVo) {
        //获取当前登录人
        queryVo.setTaskCreateBy(SecurityUtils.getUsername());
        List<FlowNoticeDto> flowNotices = flowNoticeMapper.queryNotification(queryVo);
        if(CollUtil.isEmpty(flowNotices)){
            return new ArrayList<>();
        }

        RemoteMdmSapBukrsService remoteMdmBukrsService = flowServiceFactory.getRemoteMdmBukrsService();
        RedisService redisService = flowServiceFactory.getRedisService();
        //通知状态
        Map<String, SysDictData> noticeStatusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.SYS_YES_NO);
        //公司代码
        Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(remoteMdmBukrsService);
        //流程状态
        Map<String, SysDictData> statusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.FLOW_STATUS);
        //流程类型描述
        Map<String, SysDictData> formTypeMap = CacheHelper.loadDictMap(redisService, FlowConstant.FORM_TYPE);
        flowNotices.forEach(item -> {
            //公司名称
            item.setBukrsTxt(bukrsMap.get(item.getBukrs()));
            //流程状态描述
            item.setStatusTxt(statusDicMap.get(item.getStatus()).getDictLabel());
            //流程类型描述
            item.setFormCodeTxt(formTypeMap.get(item.getFormCode()).getDictLabel());
            item.setNoticeStatusTxt(noticeStatusDicMap.get(item.getNoticeStatus()).getDictLabel());
        });

        return flowNotices;
    }

    /**
     * 我的通知统计数量
     *
     * @param queryVo OA广播的参数
     * @return List<FlowNoticeDto> 通知列表
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    @Override
    public int countFlowFormReportInfo(FlowQueryVo queryVo) {
        //获取当前登录人
        queryVo.setTaskCreateBy(SecurityUtils.getUsername());
        return flowNoticeMapper.countFlowNotice(queryVo);
    }

    private String generateFormDetailParam(FlowInstance flowInstance, NextOperatorNodeInfosDTO nextOperator){
        FlowTodoVo flowTodoVo = new FlowTodoVo();
        flowTodoVo.setBusinessId(flowInstance.getBusinessId());
        flowTodoVo.setBusinessType(flowInstance.getBusinessType());
        flowTodoVo.setProcessId(flowInstance.getFlowInstanceId());
        flowTodoVo.setTaskId(IdUtil.fastUUID());
        flowTodoVo.setNodeId(nextOperator.getNextNodeId());
        flowTodoVo.setNodeName(nextOperator.getNextNode());
        flowTodoVo.setCreateBy(nextOperator.getAd());
        flowTodoVo.setCreateByTxt(nextOperator.getName());
        flowTodoVo.setTaskCreatedAt(DateUtil.now());
        return URLEncoder.encode(JSONUtil.toJsonStr(flowTodoVo), StandardCharsets.UTF_8);
    }

}
