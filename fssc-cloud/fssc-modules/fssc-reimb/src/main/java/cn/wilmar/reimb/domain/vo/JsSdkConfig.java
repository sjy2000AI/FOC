package cn.wilmar.reimb.domain.vo;

import lombok.Data;

/**
 * @author zhoum
 */
@Data
public class JsSdkConfig {
    //企业微信的cropID
    private String corpId;
    //企业微信应用的agentId
    private String agentId;
    //生成签名的随机串
    private String nonce_str;
    //生成签名的时间戳
    private String timestamp;
    //生成签名
    private String signature;

}
