package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO;
import cn.wilmar.acrc.domain.dto.BrcrCostInfoDTO;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IHandleFssc2FlowService
 * @Description: 2.0流程处理接口
 * @Author: yangmingrui
 * @CreateAt: 2025-10-24 10:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-10-24 10:52
 * @Comments: 2.0流程处理接口
 * @version: V1.0
 */
public interface IHandleFssc2FlowService {

    /**
     * @MethodName: handleReimburseProc
     * @Description: 处理报销流程
     * @Author: yangmingrui
     * @Date: 2025/10/24 13:45
     * @param: fssc2ReimbInfo
     * @return: boolean
     */
    boolean handleReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo);

    /**
     * @MethodName: findReimbLoanList
     * @Description: 查询CCP3可报销信息
     * @Author: yangmingrui
     * @Date: 2025/12/27 14:42
     * @param: reimbBusinessId
     * @return: cn.wilmar.acrc.domain.dto.BrcrCostInfoDTO
     */
    BrcrCostInfoDTO findReimbLoanList(String reimbBusinessId);

    /**
     * @MethodName: findReimbBrcrKeys
     * @Description: 获取报销的BrcrKeys
     * @Author: yangmingrui
     * @Date: 2025/12/27 14:42
     * @param: input
     * @return: cn.wilmar.acrc.domain.dto.BrcrCostInfoDTO
     */
    BrcrCostInfoDTO findReimbBrcrKeys(List<BrcrCostDetailDTO> input);

    /**
     * @Description 获取报销单url地址
     * @param reimbBusinessId 报销单id
     * @param formType  表单类型：待办还是历史
     * @return java.lang.String
     * @Author xinpu
     * @Date 2026-03-07 15:42
     */
    String getReimbUrl(String reimbBusinessId, String formType);
}
