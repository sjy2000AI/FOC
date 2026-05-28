package cn.wilmar.flowable.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.auth.api.RemoteWxTokenService;
import cn.wilmar.flowable.config.properties.WxProperties;
import cn.wilmar.flowable.domain.wx.BaseResp;
import cn.wilmar.flowable.domain.wx.TextCardMessage;
import cn.wilmar.flowable.domain.wx.TextMessage;
import cn.wilmar.flowable.service.IWeiXinService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version V1.0
 * @Project fssc-cloud
 * @Package cn.wilmar.flowable.service
 * @InterfaceName IWeiXinService
 * @description 企业微信消息接口
 * @date 2024年10月8日 22:00
 */
@Service
@Slf4j
public class WeiXinServiceImpl implements IWeiXinService {

    private final RemoteWxTokenService remoteWxTokenService;

    private final WxProperties wxProperties;

    private final HttpMuleService httpMuleService;
    
    @Autowired
    public WeiXinServiceImpl(RemoteWxTokenService remoteWxTokenService, WxProperties wxProperties, HttpMuleService httpMuleService) {
        this.remoteWxTokenService = remoteWxTokenService;
        this.wxProperties = wxProperties;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public boolean sendTextCard(String toUser, String link, String content) {
        if(StringUtils.isEmpty(toUser)){
            return false;
        }

        return sendTextCard(Arrays.asList(toUser), link, content);
    }

    @Override
    public boolean sendTextCard(List<String> toUsers, String link, String content) {
        if(CollectionUtils.isEmpty(toUsers)){
            return false;
        }

        try {
            TextCardMessage textCardMessage = new TextCardMessage();
            textCardMessage.setTitle("消息通知");
            textCardMessage.setDescription(content);
            textCardMessage.setUrl(link);
            textCardMessage.setTouser(StringUtils.join(toUsers, "|"));
            textCardMessage.setAgentid(wxProperties.getAgentId());
            return sendMsgToWx(JSONUtil.toJsonStr(textCardMessage));
        } catch (Exception e) {
            log.error("消息发送异常, e: ", e);
            throw new ServiceException("消息发送异常, " + e.getMessage());
        }
    }

    @Override
    public boolean sendText(String toUser, String content) {
        if(StringUtils.isEmpty(toUser)){
            return false;
        }

        return sendText(Arrays.asList(toUser), content);
    }

    @Override
    public boolean sendText(List<String> toUsers, String content) {
        if(CollectionUtils.isEmpty(toUsers)){
            return false;
        }

        try {
            TextMessage textMessage = new TextMessage();
            textMessage.setContent(content);
            textMessage.setTouser(StringUtils.join(toUsers, "|"));
            textMessage.setAgentid(wxProperties.getAgentId());
            return sendMsgToWx(JSONUtil.toJsonStr(textMessage));
        } catch (Exception e) {
            log.error("消息发送异常, e: ", e);
            throw new ServiceException("消息发送异常, " + e.getMessage());
        }
    }

    private boolean sendMsgToWx(String body){
        //微信接口Token
        R<String> accessTokenRe = remoteWxTokenService.getAccessToken(SecurityConstants.INNER);
        if(R.FAIL == accessTokenRe.getCode()){
            return false;
        }

        //推送消息地址
        String url = StringUtils.format(wxProperties.getMessageUrl(), accessTokenRe.getData());
        Map<String, String> header = new HashMap<>();
        String respEntity = httpMuleService.doPost(url, body, header, "企业微信通知", InterfaceType.WX_SERVICE);
        BaseResp resp = JSONUtil.toBean(respEntity, BaseResp.class);
        if(resp == null || resp.getErrcode() != 0){
            log.error("消息发送失败, respEntity: {} ", respEntity);
            return false;
        }

        return true;
    }

}
