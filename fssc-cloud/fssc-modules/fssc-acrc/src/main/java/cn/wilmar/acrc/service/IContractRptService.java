package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IContractRptService
 * @Description: 合同报表服务
 * @Author: yangmingrui
 * @CreateAt: 2025-08-23 10:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-23 10:51
 * @Comments: 合同报表服务
 * @version: V1.0
 */
public interface IContractRptService {

    /**
     * @MethodName: getContractDeductionRecordList
     * @Description: 合同条款扣费记录报表查询
     * @Author: yangmingrui
     * @Date: 2025/8/23 11:01
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord>
     *
     */
    @Deprecated
    List<AcrcRptContractDeductionRecord> getContractDeductionRecordList(ContractDeductionFilterVO filter);

    /**
     * @MethodName: getRebateRate
     * @Description: 获取返利达成坎级信息
     * @Author: yangmingrui
     * @Date: 2025/8/23 13:51
     * @param: businessId 业务单号
     * @param: type 类型：自动获取；手动获取
     * @param: data 票折业务差异数据
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO>
     */
    List<RebateAchievementDataDTO> getRebateRate(String businessId, String type, DiffFormBillItem data);

    /**
     * @MethodName: syncCcp2ContractReport
     * @Description: 同步Ccp2合同报表数据-后端和job
     * @param: vkorg 销售组织
     * @param: sysList 系统列表
     */
    void syncCcp2ContractReport(String vkorg, List<String> sysList);
    
    /**
     * @Description 查询合同条款报表
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.ContractDeductionDto>
     */
    List<ContractDeductionDto> searchContractDeductionRecordPage(ContractDeductionFilterVO filter);

    /**
     * @Description 同步Ccp2合同报表数据-前端
     * @param filter 过滤条件
     */
    void syncCcp2ContractReportDate(ContractDeductionFilterVO filter);
}
