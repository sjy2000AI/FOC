package cn.wilmar.reimb.service;

import cn.wilmar.reimb.domain.vo.JsSdkConfig;

/**
 * @author zhouming
 * @version 1.0
 * @description: 益报销系统相关的接口类
 * @date 2024/8/29 16:19
 */
public interface IWxSdkService {


    /**
     * 获取js sdk参数配置
     * @param url 当前页面url
     * @param ticketType jsapi_ticket类型, 空默认为企业的jsapi_ticket；agent_config 应用的jsapi_ticket
     * @return:  cn.wilmar.reimb.domain.vo.JsSdkConfig js sdk参数配置
     * @author: zhouming
     * @time: 2024年11月27日 17:25
     */
    JsSdkConfig getJsSdkConfig(String url, String ticketType);

}
