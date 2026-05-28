package cn.wilmar.reimb.domain.vo.cfca;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("唤起CFCA小程序参数")
public class WakeUpParamVo {
    private String clientId;
    private String clientSecret;
    private String timestamp;
    private String nonce;
    //企微成员ID
    private String userId;
    private String adAccountNo;
    private String username;
    private String idType = "";
    private String idcardNumber = "";
    private String phoneNumber = "";
    private String nodeid;
    private String business = "";

}
