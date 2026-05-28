package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.vo.XforceFinancialDataVO;
import cn.wilmar.acrc.domain.vo.XforceReportBackRequest;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcXforceFiDataService
 * @Description: 云砺财务数据服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 16:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 16:09
 * @Comments: 提供云砺财务数据相关服务
 * @version: V1.0
 */
public interface IAcrcXforceFiDataService {

    /**
     * @MethodName: checkXforceFiData
     * @Description: 校验接收到的云砺财务数据并返回校验结果
     * @Author: yangmingrui
     * @Date: 2024/8/22 10:35
     * @param: transId
     * @param: sourceSysId
     * @param: xforceFinancialDataVO 接收到的数据
     * @return: java.util.List<java.lang.String>
     */
    List<String> checkXforceFiData(String transId, String sourceSysId, XforceFinancialDataVO xforceFinancialDataVO) throws Exception;

    /**
     * @MethodName: receiveXforceFiData
     * @Description: 接收云砺财务数据
     * @Author: yangmingrui
     * @Date: 2024/8/14 16:11
     * @param: xforceFinancialDataVO 云砺财务数据
     * @param: reportBackList 回告数据
     * @return: boolean
     */
    boolean receiveXforceFiData(XforceFinancialDataVO xforceFinancialDataVO, List<XforceReportBackRequest> reportBackList);

    /**
     * @MethodName: callXforceFiReportBackWs
     * @Description: 调用云砺财务数据回告接口
     * @Author: yangmingrui
     * @Date: 2024/8/22 10:35
     * @param: transId 传输Id
     * @param: reportBackList 回传数据
     * @return: boolean
     */
    boolean callXforceFiReportBackWs(String transId, List<XforceReportBackRequest> reportBackList);

}
