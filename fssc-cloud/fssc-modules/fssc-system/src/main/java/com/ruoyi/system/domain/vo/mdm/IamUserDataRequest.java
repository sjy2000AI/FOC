package com.ruoyi.system.domain.vo.mdm;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author zhoum
 * @version 1.0
 * @description: IAM通过MULE广播的用户数据
 * @date 2024年8月2日 16:26
 */
@ApiModel(value = "IAM通过MULE广播的用户数据")
@Data
public class IamUserDataRequest {
    //目标系统
    private String target;
    //服务名称
    private String serviceName;
    //加密数据
    private String encryptBody;

}
