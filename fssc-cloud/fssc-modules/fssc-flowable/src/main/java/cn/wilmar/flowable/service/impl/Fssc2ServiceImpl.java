package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.config.properties.Fssc2Properties;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.fssc2.FinishedVo;
import cn.wilmar.flowable.domain.fssc2.Fssc2ApproveConditionVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2ApproveResponseVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2CounterSignUserVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2EmpFilter;
import cn.wilmar.flowable.domain.fssc2.Fssc2ProcHistoryFilterVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2RoleEmplVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2TaskInstanceVO;
import cn.wilmar.flowable.domain.fssc2.UwlVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.domain.vo.FlowTodoVo;
import cn.wilmar.flowable.domain.vo.MobileFilterVo;
import cn.wilmar.flowable.service.IFssc2Service;
import cn.wilmar.flowable.util.CacheHelper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class Fssc2ServiceImpl implements IFssc2Service {

    private final RedisService redisService;

    private final Fssc2Properties fssc2Properties;

    private final HttpMuleService httpMuleService;

    private final RemoteMdmSapBukrsService remoteMdmBukrsService;

    @Autowired
    public Fssc2ServiceImpl(RedisService redisService,
                            Fssc2Properties fssc2Properties,
                            HttpMuleService httpMuleService,
                            RemoteMdmSapBukrsService remoteMdmBukrsService) {
        this.redisService = redisService;
        this.fssc2Properties = fssc2Properties;
        this.httpMuleService = httpMuleService;
        this.remoteMdmBukrsService = remoteMdmBukrsService;
    }

    @Override
    public List<FlowTodoVo> getTodoList(String adAccount, FlowQueryVo queryVo) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getTodoUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        //默认返回结果, code赋值fssc2定义的code
        R<List<UwlVo>> uwlResp = R.fail();
        uwlResp.setCode(FlowConstant.FSSC2_FAIL);
        try {
            //参数
            Map<Object, Object> paramMap = new HashMap<>();
            paramMap.put("taskCreatedBy", adAccount);
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2查询代办", InterfaceType.FSSC2_SERVICE);
            //返回
            uwlResp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
        } catch (Exception e) {
            log.error("查询FSSC2已办异常，", e);
        }

        if (!FlowConstant.FSSC2_SUCCESS.equals(uwlResp.getCode()) || CollUtil.isEmpty(uwlResp.getData())) {
            return new ArrayList<>();
        }

        //公司描述
        Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(remoteMdmBukrsService);
        List<FlowTodoVo> todoLists = new ArrayList<>();
        //当前时间
        DateTime now = DateUtil.date();
        uwlResp.getData().forEach(fssc2Uwl -> {
            FlowTodoVo flowTodoVo = new FlowTodoVo();
            flowTodoVo.setTaskId(fssc2Uwl.getTaskInstanceId());
            //待办任务类型
            flowTodoVo.setTaskType(fssc2Uwl.getTaskType());
            //任务创建时间
            Timestamp taskCreatedAt = fssc2Uwl.getTaskCreatedAt();
            String taskCreatedAtStr = DateUtil.formatDateTime(taskCreatedAt);
            flowTodoVo.setCreateTime(taskCreatedAtStr);
            flowTodoVo.setTaskCreatedAt(taskCreatedAtStr);
            flowTodoVo.setCreateBy(fssc2Uwl.getTaskCreatedBy());
            flowTodoVo.setCreateByTxt(fssc2Uwl.getTaskCreatedByTxt());
            //代办天数
            if (StringUtils.isNotEmpty(taskCreatedAtStr)) {
                long millisBetween = now.getTime() - taskCreatedAt.getTime(); // 计算毫秒差
                double daysBetween = millisBetween / (1000.0 * 60 * 60 * 24); // 转换为天数，保留小数
                // 保留两位小数
                java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");
                flowTodoVo.setTodoDays(df.format(daysBetween));
            }

            //流程ID
            flowTodoVo.setProcessId(fssc2Uwl.getProcInstanceId());
            //流程描述
            flowTodoVo.setFlowDisplayName(fssc2Uwl.getProcDisplayName());
            //单据号
            flowTodoVo.setBusinessId(fssc2Uwl.getBusinessId());
            //公司、描述
            flowTodoVo.setBukrs(fssc2Uwl.getBukrs());
            flowTodoVo.setBukrsTxt(bukrsMap.get(fssc2Uwl.getBukrs()));
            //流程类型(单据编码)
            flowTodoVo.setFormCode(fssc2Uwl.getProcType());
            flowTodoVo.setFormCodeTxt(fssc2Uwl.getProcTypeName());
            //单据类型描述
            flowTodoVo.setFormName(fssc2Uwl.getProcTypeName());
            //业务类型
            flowTodoVo.setBusinessType(fssc2Uwl.getBusinessType());
            flowTodoVo.setBusinessTypeTxt(fssc2Uwl.getBusinessTypeTxt());
            //单据提交时间
            flowTodoVo.setSubmitTime(DateUtil.formatDateTime(fssc2Uwl.getProcCreatedAt()));
            //提单人
            flowTodoVo.setSubmitor(fssc2Uwl.getProcCreatedBy());
            flowTodoVo.setSubmitorTxt(fssc2Uwl.getProcCreatedByTxt());
            //是否移动端
            String isMobile = CommonConstants.NO_FLAG;
            if (StringUtils.isNotEmpty(fssc2Uwl.getFormGroupId()) && CommonConstants.COMM_ENABLED_Y.equals(fssc2Uwl.getIsWeiXin())) {
                isMobile = CommonConstants.YES_FLAG;
            }

            flowTodoVo.setIsMobile(isMobile);
            flowTodoVo.setSystemId(SystemIdConstants.FSSC2);
            flowTodoVo.setFormCategory(fssc2Uwl.getFormGroupId());
            //2.0单据来源系统有值，取来源系统
            String sourceSystem = fssc2Uwl.getSourceSystem();
            if (SystemIdConstants.MAYCUR.equals(sourceSystem)) {
                flowTodoVo.setIsMobile(CommonConstants.YES_FLAG);
            }
            todoLists.add(flowTodoVo);
        });

        return todoLists;
    }

    @Override
    public List<FlowFinishDto> getFinishedList(MobileFilterVo mobileFilterVo) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getFinishUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        //默认返回结果, code赋值fssc2定义的code
        R<List<FinishedVo>> finishedResp = R.fail();
        finishedResp.setCode(FlowConstant.FSSC2_FAIL);
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(mobileFilterVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2查询已办", InterfaceType.FSSC2_SERVICE);
            //返回
            finishedResp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
        } catch (Exception e) {
            log.error("查询FSSC2已办异常，", e);
        }

        if (!FlowConstant.FSSC2_SUCCESS.equals(finishedResp.getCode()) || CollUtil.isEmpty(finishedResp.getData())) {
            return new ArrayList<>();
        }

        //流程状态
        Map<String, SysDictData> statusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.FLOW_STATUS);
        List<FlowFinishDto> finishedList = new ArrayList<>();
        finishedResp.getData().forEach(fssc2Finish -> {
            FlowFinishDto flowFinish = new FlowFinishDto();
            flowFinish.setFlowInstanceId(fssc2Finish.getProcInstanceId());
            //单据号
            flowFinish.setBusinessId(fssc2Finish.getBusinessId());
            //公司、描述
            flowFinish.setBukrs(fssc2Finish.getBukrs());
            flowFinish.setBukrsTxt(fssc2Finish.getBukrsTxt());
            //流程类型(单据编码)
            flowFinish.setFormCode(fssc2Finish.getProcType());
            flowFinish.setFormCodeTxt(fssc2Finish.getProcTypeName());
            //单据类型描述
            flowFinish.setFormName(fssc2Finish.getProcTypeName());
            //业务类型
            flowFinish.setBusinessType(fssc2Finish.getBusinessType());
            flowFinish.setBusinessTypeTxt(fssc2Finish.getBusinessTypeTxt());
            //流程描述
            flowFinish.setFlowDisplayName(fssc2Finish.getProcDisplayName());
            //申请人
            flowFinish.setApplicant(fssc2Finish.getApplicant());
            flowFinish.setApplicantTxt(fssc2Finish.getApplicantTxt());
            //创建人
            flowFinish.setCreateBy(fssc2Finish.getCreatedBy());
            flowFinish.setCreateByTxt(fssc2Finish.getCreatedByTxt());
            //申请时间
            flowFinish.setCreateTime(fssc2Finish.getCreatedAt());
            //任务创建日期
            flowFinish.setTaskCreatedAt(fssc2Finish.getTaskCreatedAt());
            //任务完成日期
            flowFinish.setTaskCompletedAt(fssc2Finish.getTaskCompletedAt());
            //提交轮次
            flowFinish.setSubmitRound(fssc2Finish.getSubmitRound());
            //流程状态
            String status = fssc2Finish.getStatus();
            flowFinish.setStatus(status);
            if (statusDicMap.containsKey(status)) {
                flowFinish.setStatusTxt(statusDicMap.get(status).getDictLabel());
            }

            //流程完成时间
            flowFinish.setCompletedTime(fssc2Finish.getCompletedAt());
            //流程取消时间
            flowFinish.setCanceledTime(fssc2Finish.getCanceledAt());
            //数据来源 用于前端区分
            flowFinish.setSystemId(SystemIdConstants.FSSC2);
            //任务类型
            flowFinish.setTaskType(fssc2Finish.getTaskType());
            //代办总数
            flowFinish.setTotal(fssc2Finish.getTotal());
            finishedList.add(flowFinish);
        });

        return finishedList;
    }

    @Override
    public Map<String, Integer> getTodoCount(String adAccount) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getTodoCountUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        //参数
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("userId", adAccount);
        try {
            String respEntity = httpMuleService.doGet(url, paramMap, header, "查询2.0待办数量", InterfaceType.FSSC2_SERVICE);
            R<Map<String, Integer>> resp = JSONUtil.toBean(respEntity, new TypeReference<>() {
            }, true);
            return resp.getData();
        } catch (Exception e) {
            log.error("查询2.0待办数量出现异常：", e);
        }
        return MapUtil.empty();
    }

    @Override
    public List<Fssc2TaskInstanceVO> getTaskInstanceList(Fssc2ProcHistoryFilterVO filter) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getApproveRecordsUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询FSSC2.0审批记录", InterfaceType.FSSC2_SERVICE);
            //返回
            return JSONUtil.toList(respEntity, Fssc2TaskInstanceVO.class);
        } catch (Exception e) {
            log.error("查询查询FSSC2.0审批记录异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public List<Fssc2RoleEmplVO> queryCountersignList(Fssc2EmpFilter filter) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getCountersignUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            String requestJson = JSONUtil.toJsonStr(filter);
            String respEntity = httpMuleService.doPost(url, requestJson, header,
                    "查询FSSC2.0加签人信息", InterfaceType.FSSC2_SERVICE);
            //返回
            return JSONUtil.toList(respEntity, Fssc2RoleEmplVO.class);
        } catch (Exception e) {
            log.error("查询FSSC2.0加签人信息异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public List<Fssc2CounterSignUserVO> queryMbCountersignList(Fssc2EmpFilter filter) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getMbCounterSignUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            //url参数
            Map<String, Object> params = new HashMap<>();
            params.put("emp", filter.getEmpName());
            params.put("maxHint", filter.getMaxHint());

            String fullUrl = httpMuleService.buildUrlWithParams(url, params);

            String respEntity = httpMuleService.doPost(fullUrl, StringUtils.EMPTY, header,
                    "2.0移动端加签人信息", InterfaceType.FSSC2_SERVICE);
            //返回
            if (StringUtils.isNotEmpty(respEntity)) {
                JSONObject jsonObject = JSONUtil.parseObj(respEntity);
                if (ObjectUtil.isNotEmpty(jsonObject)) {
                    JSONArray usersArray = jsonObject.getJSONArray("Users");
                    if (ObjectUtil.isNotEmpty(usersArray)) {
                        return usersArray.toList(Fssc2CounterSignUserVO.class);
                    }
                }
            }
        } catch (Exception e) {
            log.error("查询2.0移动端加签人信息异常，", e);
        }

        return Collections.emptyList();
    }

    @Override
    public Fssc2ApproveResponseVO fssc2WxApprove(Fssc2ApproveConditionVO approveConditionVO) {
        Fssc2ApproveResponseVO response = new Fssc2ApproveResponseVO(true, StringUtils.EMPTY);
        //接口地址
        String url = fssc2Properties.getConfigApi().getMobileApproveUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //url参数
            Map<String, Object> params = new HashMap<>();
            params.put("process_objectid", approveConditionVO.getProcessObjectid());
            params.put("FormID", approveConditionVO.getFormId());
            params.put("process_instanceid", approveConditionVO.getProcessInstanceid());
            params.put("task_instanceid", approveConditionVO.getTaskInstanceid());
            params.put("approve_result", approveConditionVO.getApproveResult());
            params.put("NextTaskId", approveConditionVO.getNextTaskId());
            params.put("isRejectSpec", approveConditionVO.getIsRejectSpec());
            params.put("approve_comments", approveConditionVO.getApproveComments());
            params.put("extraApprovers", approveConditionVO.getExtraApprovers());

            LoginUser loggedUser = SecurityUtils.getLoginUser();
            if (loggedUser != null && loggedUser.getSysUser() != null) {
                params.put("sso_ticket", loggedUser.getSysUser().getUserHrId());
            }

            //将参数拼接在请求url中
            String fullUrl = httpMuleService.buildUrlWithParams(url, params);

            String respEntity = httpMuleService.doPost(fullUrl, StringUtils.EMPTY, header,
                    "调用2.0移动审批接口", InterfaceType.FSSC2_SERVICE);
            //返回
            response = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        } catch (Exception e) {
            response.setResult(false);
            response.setMessage("调用2.0移动审批接口异常!");
            log.error("调用2.0移动审批接口异常，", e);
        }
        return response;
    }

    private String getAuthorization() {
        //Basic认证
        String username = fssc2Properties.getBasicAuth().getUsername();
        String password = fssc2Properties.getBasicAuth().getPassword();
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.US_ASCII));
        return "Basic " + new String(encodedAuth);
    }

}
