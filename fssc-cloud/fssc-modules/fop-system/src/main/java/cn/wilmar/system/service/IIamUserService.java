package cn.wilmar.system.service;


import cn.wilmar.system.domain.IamSyncData;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * 
 * @author shijunyi
 */
public interface IIamUserService
{
    /**
     * IAM推送的用户
     * @param encryptBody 加密的用户数据
     * @return com.ruoyi.system.domain.IamSyncData
     * @author zhoum
     * @date 2024年8月3日 15:35
     */
    R<IamSyncData> receiveIamUserData(String encryptBody);
}
