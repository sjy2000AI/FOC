package cn.wilmar.reimb.service;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 益报销系统相关的接口类
 * @date 2024/8/29 16:19
 */
public interface IMaycurService {

    /**
     * 获取每刻单点登录的URL
     *
     * @param adAccount 域账号
     * @return: java.lang.String 每刻单点登录URL
     * @author: zhanliangliang
     * @time: 2024/9/2 13:19
     */
    String getMaycurUrl(String adAccount);
}
