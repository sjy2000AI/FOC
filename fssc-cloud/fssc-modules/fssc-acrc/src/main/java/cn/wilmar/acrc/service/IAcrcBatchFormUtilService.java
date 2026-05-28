package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.domain.DiffFormTally;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcBatchFormUtilService
 * @Description: 对账平台批次表单工具服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-05-09 10:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-05-09 10:02
 * @Comments: 对账平台批次表单工具服务类
 * @version: V1.0
 */
public interface IAcrcBatchFormUtilService {

    /**
     * @MethodName: joinSpecUntallyProc
     * @Description: 数据加入指定的未理货单据中
     * @Author: yangmingrui
     * @Date: 2024/5/9 9:17
     * @param: itemList
     * @param: itemProcList
     */
    void joinSpecUntallyProc(String businessId, List<DiffFormTally> itemList, List<AcrcFormItemProcess> itemProcList);

}
