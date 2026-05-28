package com.ruoyi.file.service;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.file.service
 * @InterfaceName: IFssc2Service
 * @Description: 2.0相关接口
 * @Author: yangmingrui
 * @CreateAt: 2025-04-29 9:45
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-29 9:45
 * @Comments: 2.0相关接口
 * @version: V1.0
 */
public interface IFssc2Service {

    /**
     * @MethodName: queryFssc2SharePointUrl
     * @Description: 查询FSSC2SharePointUrl
     * @Author: yangmingrui
     * @Date: 2025/4/28 21:28
     * @param: businessId
     * @param: fromUrl
     * @return: java.lang.String
     */
    String queryFssc2SharePointUrl(String businessId, String fromUrl);

}
