package com.wilmar.common.esign.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.utils.SysConfigCacheUtil;
import com.wilmar.common.esign.constant.ESignConstant;
import com.wilmar.common.esign.domain.*;
import com.wilmar.common.esign.enums.MuleServiceName;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version 1.0
 * @description: ESign签署流程服务
 * @date 2025年4月12日 15:45
 */
@Slf4j
@Service
public class ESignFlowsService {

    private final HttpMuleService httpMuleService;

    private final ESignFileService esignFileService;

    private final ESignOrganizeService esignOrganizeService;

    public ESignFlowsService(HttpMuleService httpMuleService, ESignFileService esignFileService, ESignOrganizeService esignOrganizeService) {
        this.httpMuleService = httpMuleService;
        this.esignFileService = esignFileService;
        this.esignOrganizeService = esignOrganizeService;
    }

    /**
     * 创建签署流程
     *
     * 该函数用于根据提供的文件ID、签署人信息创建一个签署流程。
     *
     * @param fileInfo 文件的附件信息
     * @param initiator 签署人的姓名
     * @param signer 签署人的手机号码
     * @return 返回创建的签署流程的标识符或相关信息，当前实现返回null
     * @throws Exception 如果创建签署流程过程中发生错误，抛出异常
     */
    public String createSignFlow(FileFormInfo fileInfo, ESignInitiator initiator, ESignSigner signer) throws Exception {
        if(initiator == null || signer == null){
            throw new ServiceException("签署人信息不能为空");
        }

        //1、先上传文件到e签宝
        String esignFileKey = esignFileService.upload(fileInfo);
        //2、赋值签署流程信息
        ESignFlows eSignFlow = new ESignFlows();
        eSignFlow.setBizNo("");
        //2、赋值发起人信息
        eSignFlow.setInitiatorAccountId(initiator.getInitiatorAccountId());
        eSignFlow.setInitiatorName(initiator.getInitiatorName());
        eSignFlow.setInitiatorMobile(initiator.getInitiatorMobile());
        eSignFlow.setInitiatorOrganizeNo(initiator.getInitiatorOrganizeNo());
        eSignFlow.setInitiatorOrganizeId(initiator.getInitiatorOrganizeId());
        eSignFlow.setInitiatorUniqueId(initiator.getInitiatorUniqueId());
        //3、赋值签署人信息
        eSignFlow.getSigners().add(signer);
        //3、发起签署流程
        MuleServiceName signFlowsSrv = MuleServiceName.CREATE_SIGN_FLOWS;
        //请求header参数
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FSSC3);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, SystemIdConstants.ESIGN);
        headers.put(MuleHeaderContants.SERVICE_NAME, signFlowsSrv.getServiceName());
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        //发送请求
        String transId = headers.get(MuleHeaderContants.TRANS_ID);
        String url = SysConfigCacheUtil.getCacheObject(ESignConstant.ESIGN_CREATE_SIGN_FLOWS_URL);
        String paramJson = JSONUtil.toJsonStr(eSignFlow);
        log.error("创建签署流程，transId: {}, 原始参数：{}", transId, paramJson);
        //调用接口
        String respEntity = httpMuleService.doPost(url, paramJson, headers,
                signFlowsSrv.getServiceDesc(), InterfaceType.ESIGN_SERVICE);
        log.error("创建签署流程，transId: {}, 响应参数：{}", transId, respEntity);
        ESignResponse<OrganizationResp> esignResp  = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        if(esignResp.isSuccess()){
        }

        return null;
    }

}
