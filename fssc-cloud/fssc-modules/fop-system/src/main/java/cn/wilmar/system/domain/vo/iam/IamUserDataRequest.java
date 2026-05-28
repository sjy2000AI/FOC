package cn.wilmar.system.domain.vo.iam;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author shijunyi
 * @version 1.0
 * @description: IAM通过MULE广播的用户数据
 */

@ApiModel(value = "IAM的应用账户下发request")
@Data
public class IamUserDataRequest {
    //目标系统
    private String target;
    //服务名称
    private String serviceName;
    //加密数据
    private String encryptBody;
}
