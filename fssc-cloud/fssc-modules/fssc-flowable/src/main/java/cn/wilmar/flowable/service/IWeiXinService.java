package cn.wilmar.flowable.service;

import java.util.List;

/**
 * @author zhouming
 * @version V1.0
 * @Project fssc-cloud
 * @Package cn.wilmar.flowable.service
 * @InterfaceName IWeiXinService
 * @description 企业微信消息接口
 * @date 2024年10月8日 22:00
 */
public interface IWeiXinService {

    boolean sendTextCard(String toUser, String link, String content);

    boolean sendTextCard(List<String> toUsers, String link, String content);

    boolean sendText(String toUser, String content);

    boolean sendText(List<String> toUsers, String content);

}
