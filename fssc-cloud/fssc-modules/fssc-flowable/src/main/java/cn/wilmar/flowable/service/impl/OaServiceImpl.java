package cn.wilmar.flowable.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.config.properties.MuleProperties;
import cn.wilmar.flowable.domain.oa.*;
import cn.wilmar.flowable.domain.vo.FlowForwardReqVo;
import cn.wilmar.flowable.domain.vo.FlowForwardRespVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.service.IOaService;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.*;

import static org.springframework.web.util.UriComponentsBuilder.fromHttpUrl;

/**
 * @author zhouming
 * @version : V1.0
 * @project: fssc-cloud
 * @package: cn.wilmar.flowable.service.impl
 * @className: OaServiceImpl
 * @description:
 * @date : 2024年3月19日 17:52
 */
@Service
@Slf4j
@EnableAsync
public class OaServiceImpl implements IOaService {

    private final RedisService redisService;

    private final MuleProperties muleProperties;

    private final HttpMuleService httpMuleService;

    private final String targetSysId;

    private final CacheManager cacheManager;

    @Autowired
    public OaServiceImpl(RedisService redisService, MuleProperties muleProperties, HttpMuleService httpMuleService, CacheManager cacheManager) {
        this.redisService = redisService;
        this.muleProperties = muleProperties;
        this.targetSysId = muleProperties.getOa().getTargetSysId();
        this.httpMuleService = httpMuleService;
        this.cacheManager = cacheManager;
    }

    @Override
    public Long getUserInfo(String adAccount) {
        Long userId = SpringUtils.getAopProxy(this).getOAUser(adAccount);
        if (OAConstants.OA_NOT_EXISTS_USER == userId || userId == null) {
            Cache cache = cacheManager.getCache(CacheConstants.AD_MAPPED_OA_USER);
            if (cache != null) {
                cache.evict(adAccount);
            }
        }

        return userId;
    }

    @Cacheable(value = CacheConstants.AD_MAPPED_OA_USER, key = "#adAccount")
    @Override
    public long getOAUser(String adAccount) {
        MuleProperties.Header userApi = muleProperties.getOa().getUserApi();
        String uuid = IdUtil.fastUUID();
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, userApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        //url参数
        Map<String, Object> params = Map.of("loginId", adAccount);
        //调用接口
        String respEntity = httpMuleService.doGet(userApi.getUrl(), params, header, "域账号转为OA员工号", InterfaceType.OA_WORKFLOW);
        //解析返回消息
        final String result = JSONUtil.parse(respEntity).getByPath("result").toString();
        return StringUtils.isEmpty(result) ? OAConstants.OA_NOT_EXISTS_USER : Long.parseLong(result);
    }

    @Override
    public List<WorkflowBaseInfo> searchWorkflow() {
        ArrayList<WorkflowBaseInfo> workflowInfos = new ArrayList<>();
        MuleProperties.Header flowCatalogApi = muleProperties.getOa().getFlowCatalogApi();
        //设置头部信息
        String transId = IdUtil.fastUUID();
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, flowCatalogApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, transId);
        //定义共享3.0的目录名称 "EPM3.0"
        String cfgKey = FlowConstant.OA_FSSC3_FLOW_TYPE_NAME;
        final String typeName = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
        try {
            //调用接口
            String url = fromHttpUrl(flowCatalogApi.getUrl())
                    .buildAndExpand(typeName).encode().toString();
            String respStr = httpMuleService.doGet(url, header, "获取OA工作流信息", InterfaceType.OA_WORKFLOW);
            WorkflowResult workflowResult = JSONUtil.toBean(respStr, JSONConfig.create().setIgnoreCase(true), WorkflowResult.class);
            if (null != workflowResult) {
                return workflowResult.getWorkFlowInfos();
            }

            return workflowInfos;
        } catch (Exception e) {
            log.error("获取OA工作流信息异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_GET_OA_FLOW.getMsg());
        }

    }

    @Override
    public String createWorkFlow(WorkflowDto workflowDto) {
        if (workflowDto == null) {
            throw new ServiceException(MsgPoolCode.E_PARA_NULL.getMsg());
        }

        String transId = IdUtil.fastUUID();
        MuleProperties.Header createFlowApi = muleProperties.getOa().getCreateFlowApi();
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, createFlowApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, transId);
        //调用接口
        final String requestJson = JSONUtil.toJsonStr(workflowDto);
        String respEntity = httpMuleService.doPost(createFlowApi.getUrl(), requestJson, header, "创建OA流程", InterfaceType.OA_WORKFLOW);
        //返回
        String createFlowRes = OAConstants.WORKFLOW_STATE_UNKNOWN;
        try {
            createFlowRes = JSONUtil.parse(respEntity).getByPath("message").toString();
        } catch (Exception e) {
            log.error("OA创建流程异常，trans_id:{}, e: ", transId, e);
        }

        return createFlowRes;
    }

    @Override
    public String submitWorkFlow(SubmitFlowRequest submitFlowRequest) {
        if (submitFlowRequest == null) {
            throw new ServiceException(MsgPoolCode.E_PARA_NULL.getMsg());
        }

        String transId = IdUtil.fastUUID();
        MuleProperties.Header submitFlowApi = muleProperties.getOa().getSubmitFlowApi();
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, submitFlowApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, transId);
        try {
            //调用接口
            final String requestJson = JSONUtil.toJsonStr(submitFlowRequest);
            String respEntity = httpMuleService.doPut(submitFlowApi.getUrl(), requestJson, header, "OA提交流程", InterfaceType.OA_WORKFLOW);

            //返回
            return JSONUtil.parse(respEntity).getByPath("message").toString();
        } catch (Exception e) {
            log.error("OA提交流程异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_SUBMIT_FLOW.getMsg());
        }
    }

    @Override
    public WorkflowTodoResp getTodoList(Long userId, FlowQueryVo queryVo) {
        if (queryVo == null || userId == null) {
            throw new ServiceException(MsgPoolCode.E_PARA_NULL.getMsg());
        }

        MuleProperties.Header todoApi = muleProperties.getOa().getTodoApi();
        final Map<String, String> header = buildMuleHeader(todoApi);
        String transId = header.get(MuleHeaderContants.TRANS_ID);
        try {
            String cfgKey = FlowConstant.OA_FSSC3_FLOW_TYPE_ID;
            final String flowTypeId = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
            //调用接口
            final Map<Object, Object> paramMap = new HashMap<>();
            paramMap.put("userid", String.valueOf(userId));
            paramMap.put("workflowType", flowTypeId);
            paramMap.put("pageNo", String.valueOf(queryVo.getPageNum()));
            paramMap.put("pageSize", String.valueOf(queryVo.getPageSize()));
            final String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(todoApi.getUrl(), requestJson, header, "OA查询代办", InterfaceType.OA_WORKFLOW);
            return JSONUtil.toBean(respEntity, WorkflowTodoResp.class);
        } catch (Exception e) {
            log.error("OA获取代办异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_GET_UWL.getMsg());
        }
    }

    @Override
    public boolean revokeWorkFlow(String userId, String flowInstanceId) {
        MuleProperties.Header revokeWorkflowApi = muleProperties.getOa().getRevokeWorkflowApi();
        //设置mule header
        Map<String, String> header = buildMuleHeader(revokeWorkflowApi);
        //参数
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("userid", userId);
        paramMap.put("requestId", flowInstanceId);
        String requestStr = JSONUtil.toJsonStr(paramMap);
        String responseStr = httpMuleService.doPost(revokeWorkflowApi.getUrl(), requestStr, header, "OA流程撤回", InterfaceType.OA_WORKFLOW);
        String status = JSONUtil.parse(responseStr).getByPath("status").toString();
        return CommonConstants.SUCCESS.equals(status);
    }

    @Override
    public WorkflowNodeInfoResp getWorkflowNodeInfo(String workflowDefId) {
        MuleProperties.Header nodeInfoApi = muleProperties.getOa().getNodeInfoApi();
        //设置mule header
        Map<String, String> header = buildMuleHeader(nodeInfoApi);
        String transId = header.get(MuleHeaderContants.TRANS_ID);
        try {
            //参数
            String url = fromHttpUrl(nodeInfoApi.getUrl())
                    .buildAndExpand(workflowDefId).encode().toString();
            String respEntity = httpMuleService.doGet(url, header, "根据流程定义ID获取OA节点信息", InterfaceType.OA_WORKFLOW);
            return JSONUtil.toBean(respEntity, WorkflowNodeInfoResp.class);
        } catch (Exception e) {
            log.error("OA根据流程ID获取OA节点信息，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_GET_NODE_INFO.getMsg());
        }
    }

    @Override
    public boolean cancelWorkFlow(String flowInstanceId) {
        MuleProperties.Header cancelWorkFlowApi = muleProperties.getOa().getCancelWorkflowApi();
        //设置mule header
        Map<String, String> header = buildMuleHeader(cancelWorkFlowApi);
        //参数
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("requestId", flowInstanceId);
        String requestStr = JSONUtil.toJsonStr(paramMap);
        String responseStr = httpMuleService.doPost(cancelWorkFlowApi.getUrl(), requestStr, header, "删除OA流程", InterfaceType.OA_WORKFLOW);
        String status = JSONUtil.parse(responseStr).getByPath("status").toString();
        return CommonConstants.SUCCESS.equals(status);
    }

    @Async
    @Override
    public Boolean cancelWorkFlow(String businessId, String workflowId) {
        MuleProperties.Header cancelWorkFlowApi = muleProperties.getOa().getCancelWorkflowApi();
        //设置mule header
        Map<String, String> header = buildMuleHeader(cancelWorkFlowApi);
        //参数
        Map<String, String> paramMap = new HashMap<>();
        //增加单据号，审批流程编码用于超时作废 zhoum 2024年11月13日 10:44
        paramMap.put("businessId", businessId);
        paramMap.put("workflowId", workflowId);
        String requestStr = JSONUtil.toJsonStr(paramMap);
        String responseStr = httpMuleService.doPost(cancelWorkFlowApi.getUrl(), requestStr, header, "删除OA流程", InterfaceType.OA_WORKFLOW);
        String status = JSONUtil.parse(responseStr).getByPath("status").toString();
        return CommonConstants.SUCCESS.equals(status);
    }

    /**
     * 流程预览
     *
     * @param flowInstanceId 流程ID
     * @return boolean
     * @author zhoum
     * @date 2024年4月28日 13:52
     */
    @Override
    public List<PreviewFlowNodeInfo> previewWorkFlow(String flowInstanceId) {
        List<PreviewFlowNodeInfo> previewInfos = new ArrayList<>();
        if (StringUtils.isEmpty(flowInstanceId)) {
            return previewInfos;
        }

        final MuleProperties.Header previewFlowApi = muleProperties.getOa().getPreviewWorkflowApi();
        final Map<String, String> muleHeader = buildMuleHeader(previewFlowApi);
        String transId = muleHeader.get(MuleHeaderContants.TRANS_ID);
        try {
            //调用接口
            final Map<Object, Object> paramMap = new HashMap<>();
            paramMap.put("requestId", flowInstanceId);
            final String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(previewFlowApi.getUrl(), requestJson, muleHeader, "OA流程预测", InterfaceType.OA_WORKFLOW);
            PreviewFlowResult previewResult = JSONUtil.toBean(respEntity, PreviewFlowResult.class);
            if (previewResult == null || !CommonConstants.SUCCESS.equals(previewResult.getStatus())
                    || previewResult.getData() == null) {
                return previewInfos;
            }

            previewInfos = previewResult.getData().getNodeInfo();
        } catch (Exception e) {
            log.error("OA审批预测查询异常，trans_id:{}, e: ", transId, e);
        }

        return previewInfos;
    }

    /**
     * 流程单据新增或更新
     *
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    @Override
    public EditFormFieldResp editFormFields(Map<String, Object> paramMap) {
        MuleProperties.Header editFormFieldsApi = muleProperties.getOa().getEditFormFieldsApi();
        //设置mule header
        Map<String, String> muleHeader = buildMuleHeader(editFormFieldsApi);
        String transId = muleHeader.get(MuleHeaderContants.TRANS_ID);
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(editFormFieldsApi.getUrl(), requestJson, muleHeader, "OA新增或更新单据字段", InterfaceType.OA_WORKFLOW);
            log.error("OA新增或更新单据字段接口，trans_id:{}, requestJson:{}, resp: {}", transId, requestJson, respEntity);
            return JSONUtil.toBean(respEntity, EditFormFieldResp.class);
        } catch (Exception e) {
            log.error("OA新增或更新单据字段接口异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_EDIT_OA_FIELD.getMsg());
        }
    }

    /**
     * 获取当前节点|操作者信息
     *
     * @param flowInstanceId 流程号
     * @return boolean
     * @author zhoum
     * @date 2024年4月19日 11:24
     */
    @Override
    public CurrentApproverResp getCurrentApprover(String flowInstanceId) {
        if (StringUtils.isEmpty(flowInstanceId)) {
            return CurrentApproverResp.error();
        }

        MuleProperties.Header currentApprApi = muleProperties.getOa().getCurrentApproverApi();
        //设置头部信息
        String transId = IdUtil.fastUUID();
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, currentApprApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, transId);
        try {
            //调用接口
            String url = fromHttpUrl(currentApprApi.getUrl()).buildAndExpand(flowInstanceId).encode().toString();
            String respStr = httpMuleService.doGet(url, header, "获取当前节点审批人信息", InterfaceType.OA_WORKFLOW);
            return JSONUtil.toBean(respStr, JSONConfig.create().setIgnoreCase(true), CurrentApproverResp.class);
        } catch (Exception e) {
            log.error("获取当前节点审批人信息异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_GET_OA_APPROVER.getMsg());
        }
    }

    @Override
    public FlowForwardRespVo forward(FlowForwardReqVo reqVo) {
        MuleProperties.Header forwardApi = muleProperties.getOa().getForwardApi();
        //设置头部信息
        String transId = IdUtil.fastUUID();
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, forwardApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, transId);
        header.put(MuleHeaderContants.SUBMIT_TIME, String.valueOf(new Date().getTime()));
        try {
            final String requestJson = JSONUtil.toJsonStr(reqVo);
            String respEntity = httpMuleService.doPost(forwardApi.getUrl(), requestJson, header, "OA流程转办/转发/加签", InterfaceType.OA_WORKFLOW);
            return JSONUtil.toBean(respEntity, JSONConfig.create().setIgnoreCase(true), FlowForwardRespVo.class);
        } catch (Exception e) {
            log.error("转发转办加签异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException(MsgPoolCode.E_GET_OA_ASSIGN.getMsg());
        }
    }

    private Map<String, String> buildMuleHeader(MuleProperties.Header configApi) {
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, muleProperties.getSourceSysId());
        header.put(MuleHeaderContants.TARGET_SYS_ID, targetSysId);
        header.put(MuleHeaderContants.SERVICE_NAME, configApi.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        return header;
    }

}
