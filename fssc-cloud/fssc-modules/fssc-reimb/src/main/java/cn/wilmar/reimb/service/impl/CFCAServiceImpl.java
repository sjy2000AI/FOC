package cn.wilmar.reimb.service.impl;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.reimb.config.MuleProperties;
import cn.wilmar.reimb.constant.Constants;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpParamVo;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpRespVo;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpResultVo;
import cn.wilmar.reimb.service.ICFCAService;
import cn.wilmar.reimb.util.CFCAEncryptService;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import cn.wilmar.reimb.util.user.UserUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @author zhouming
 * @version 1.0
 * @description: cfca相关服务
 * @date 2025年2月28日 17:14
 */
@Slf4j
@Service
public class CFCAServiceImpl implements ICFCAService {

    private final MuleProperties muleProperties;

    private final String targetSysId;

    private final HttpMuleService httpMuleService;

    private final RemoteUserService remoteUserService;

    private final CFCAEncryptService cfcaEncryptService;

    @Autowired
    public CFCAServiceImpl(MuleProperties muleProperties, HttpMuleService httpMuleService, RemoteUserService remoteUserService, CFCAEncryptService cfcaEncryptService) {
        this.muleProperties = muleProperties;
        this.targetSysId = muleProperties.getCfca().getTargetSysId();
        this.httpMuleService = httpMuleService;
        this.remoteUserService = remoteUserService;
        this.cfcaEncryptService = cfcaEncryptService;
    }

    /**
     * @MethodName getWakeUpParam
     * @description 获取CFCA小程序待签内容
     * @return oa用户ID
     * @author zhouming
     * @date 2024年3月17日 10:45
     */
    @Override
    public R<WakeUpRespVo> getWakeUpParam(String wxUserId) {
        //设置mule header
        MuleProperties.CFCA cfca = muleProperties.getCfca();
        MuleProperties.Header wakeUpParamCfg = cfca.getWakeUpParam();
        Map<String, String> header = buildMuleHeader(wakeUpParamCfg);
        String transId = header.get(MuleHeaderContants.TRANS_ID);
        SysUser loggedSysUser = UserUtils.getLoggedSysUser(remoteUserService);
        //请求参数
        String timestamp = createTimestamp();
        String nonce = createNonceStr();
        WakeUpParamVo wakeUpParamVo = new WakeUpParamVo();
        wakeUpParamVo.setClientId(cfca.getClientId());
        wakeUpParamVo.setClientSecret(cfca.getClientSecret());
        wakeUpParamVo.setTimestamp(timestamp);
        wakeUpParamVo.setNonce(nonce);
        wakeUpParamVo.setUserId(wxUserId);
        wakeUpParamVo.setAdAccountNo(loggedSysUser.getUserName());
        wakeUpParamVo.setUsername(loggedSysUser.getNickName());
        wakeUpParamVo.setNodeid(cfca.getNodeId());
        wakeUpParamVo.setBusiness(cfca.getBusiness());
        //sm4加密
        String key = cfcaEncryptService.keyGenerator();
        //加密信封
        header.put(Constants.HEADER_ENVELOP, cfcaEncryptService.envelopeData(key));
        //参数
        String encryptBody = cfcaEncryptService.sm4Encrypt(key, JSONUtil.toJsonStr(wakeUpParamVo));
        String paramJson = JSONUtil.toJsonStr(Map.of("encryptedText", encryptBody));
        log.error("获取唤起串号，transId: {}, 原始参数：{}", transId, JSONUtil.toJsonStr(wakeUpParamVo));
        //调用接口
        String respEntity = httpMuleService.doPost(wakeUpParamCfg.getUrl(), paramJson, header,
                "获取唤起串号", InterfaceType.CFCA_SERVICE);
        log.error("获取唤起串号，transId: {}, 响应参数：{}", transId, respEntity);
        try {
            return buildWakeUpResp(respEntity);
        } catch (Exception e){
            log.error("获取唤起串号异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("获取唤起小程序串号异常！");
        }
    }

    /**
     * @MethodName getWakeUpResult
     * @description 获取CFCA小程序待签内容
     * @param wakeUpResultVo 唤起的串号
     * @return oa用户ID
     * @author zhouming
     * @date 2024年3月17日 10:45
     */
    @Override
    public R<WakeUpRespVo> getWakeUpResult(WakeUpResultVo wakeUpResultVo) {
        if(wakeUpResultVo == null || StringUtils.isBlank(wakeUpResultVo.getVerifyContent())){
            throw new ServiceException("小程序串号合验结果查询接口参数不能为空！");
        }

        //设置mule header
        MuleProperties.Header wakeUpResultCfg = muleProperties.getCfca().getWakeUpResult();
        Map<String, String> header = buildMuleHeader(wakeUpResultCfg);
        String transId = header.get(MuleHeaderContants.TRANS_ID);
        //参数
        String requestJson = JSONUtil.toJsonStr(wakeUpResultVo);
        //调用接口
        String respEntity = httpMuleService.doPost(wakeUpResultCfg.getUrl(), requestJson, header,
                "串号合验结果", InterfaceType.CFCA_SERVICE);
        try {
            return buildWakeUpResp(respEntity);
        } catch (Exception e){
            log.error("串号合验结果异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("小程序串号合验结果异常！");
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

    private R<WakeUpRespVo> buildWakeUpResp(String respEntity) {
        R<String> cfcaResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        int cfcaRespCode = cfcaResp.getCode();
        //31 请用户先去企微小程序申请证书; 501	初始化; 502 校验中; 返回200给前端，前端根据code操作
        if(31 == cfcaRespCode || 501 == cfcaRespCode || 502 == cfcaRespCode){
            return R.ok(new WakeUpRespVo(cfcaRespCode), cfcaResp.getMsg());
        }
        
        if(R.SUCCESS != cfcaRespCode){
            return R.fail(new WakeUpRespVo(cfcaRespCode), cfcaResp.getMsg());
        }

        String wakeUpParam = cfcaResp.getData();
        return R.ok(new WakeUpRespVo(cfcaRespCode, wakeUpParam), cfcaResp.getMsg());
    }


    private String createNonceStr() {
        return String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private String createTimestamp() {
        return Long.toString(System.currentTimeMillis());
    }

}
