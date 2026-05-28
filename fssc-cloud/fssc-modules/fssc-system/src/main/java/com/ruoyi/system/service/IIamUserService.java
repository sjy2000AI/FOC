package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.IamSyncData;

/**
 * @author zhoum
 * @version 1.0
 * @description Iam Serice
 * @date 2024年8月2日 15:28
 */
public interface IIamUserService {

    /**
     * IAM推送的用户
     * @param encryptBody 加密的用户数据
     * @return com.ruoyi.system.domain.IamSyncData
     * @author zhoum
     * @date 2024年8月3日 15:35
     */
    R<IamSyncData> receiveIamUserData(String encryptBody);

}
