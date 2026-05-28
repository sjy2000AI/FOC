package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcBatchForm;
import cn.wilmar.acrc.api.domain.BillMergeDataDTO;
import cn.wilmar.acrc.domain.vo.TaxBillingInfoVo;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcBatchFormService
 * @Description: 对账平台对账批次数据服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-04 9:26
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-04 9:26
 * @Comments: 提供针对对账批次数据的服务
 * @version: V1.0
 */
public interface IAcrcBatchFormService {

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 9:36
     * @param: acrcBatchForm
     * @return: boolean
     */
    boolean saveBatchForm(AcrcBatchForm acrcBatchForm) throws Exception;

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 更新或保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 9:36
     * @param: acrcBatchForm
     * @return: boolean
     */
    boolean saveOrUpdateBatchForm(AcrcBatchForm acrcBatchForm) throws Exception;

    /**
     * @MethodName: deleteBatchForm
     * @Description: 删除对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 9:55
     * @param: acrcBatchForm
     * @return: boolean
     */
    boolean deleteBatchForm(AcrcBatchForm acrcBatchForm) throws Exception;

    /**
     * @MethodName: deleteFormByBatchNo
     * @Description: 根据对账批次号删除对账批次
     * @Author: yangmingrui
     * @Date: 2024/1/4 11:09
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    boolean deleteFormByBatchNo(String batchNo) throws Exception;

    /**
     * @MethodName: deleteBatchMarkDeleMkt
     * @Description: 删除对账批次标记删除客户数据
     * @Author: yangmingrui
     * @Date: 2026/3/26 15:40
     * @param: batchNo
     * @return: boolean
     */
    boolean deleteBatchMarkDeleMkt(String batchNo) throws Exception;

    /**
     * @MethodName: queryBatchForm
     * @Description: 查询对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:02
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: cn.wilmar.acrc.domain.AcrcBatchForm
     */
    AcrcBatchForm queryBatchForm(String batchNo, String sourceType) throws Exception;

    /**
     * @MethodName: checkForOps
     * @Description: 前端运维页面删除对账批次校验逻辑
     * @Author: yangmingrui
     * @Date: 2024/5/7 21:45
     * @return: java.lang.String
     */
    String checkForOps(String batchNo);

    /**
     * @MethodName: checkLoanValid
     * @Description: 删除批次时校验借贷项信息
     * @Author: yangmingrui
     * @Date: 2025/4/14 14:27
     * @param: batchNo
     * @return: java.lang.String
     */
    String checkLoanValid(String batchNo);

    /**
     * @MethodName: deleteQuanDiffDraftById
     * @Description: 删除量差流程草稿
     * @Author: yangmingrui
     * @Date: 2024/5/16 21:27
     * @param: busIdList
     */
    void deleteQuanDiffDraftById(List<String> busIdList);

    /**
     * @MethodName: checkForOpsProc
     * @Description: 前端运维页面撤回并作废流程校验逻辑
     * @Author: yangmingrui
     * @Date: 2024/5/7 21:45
     * @param: businessId 单据号
     * @return: java.lang.String
     */
    String checkForOpsProc(String businessId);

    /**
     * @MethodName: cancelProcessHandle
     * @Description: 撤回并作废流程处理
     * @Author: yangmingrui
     * @Date: 2024/5/23 18:11
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    R<Boolean> cancelProcessHandle(String businessId);

    /**
     * @Description 根据对账批次号和分组号清单取消匹配
     * @param businessId 单据号
     * @param batchNo 对账批次号
     * @param groupNoList 分组号清单
     * @return boolean
     * @Author xinpu
     * @Date 2024-10-25 15:30
     */
    boolean cancelMatch(String businessId, String batchNo, List<Integer> groupNoList);

    /**
     * @MethodName: saveTaxBillingInfo
     * @Description: 保存金税开票信息
     * @Author: yangmingrui
     * @Date: 2024/11/5 10:54
     * @param: taxBillingInfoVo
     * @return: boolean
     */
    boolean saveTaxBillingInfo(TaxBillingInfoVo taxBillingInfoVo);

    /**
     * @Description 根据对账批次号重出结算
     * @param batchNo 对账批次号
     * @Author xinpu
     * @Date 2024-11-11 16:20
     */
    void resettlementByBatchNo(String batchNo);

    /**
     * @MethodName: resettlementByBatchNo
     * @Description: 对账批次重出结算处理
     * @Author: yangmingrui
     * @Date: 2025/3/3 16:24
     * @param: batchNo 对账批次号
     * @param: businessId 业务单号
     * @param: mtchReason 匹配原因
     * @param: mtchReasonTxt 匹配原因文本
     */
    void resettlementByBatchNo(String batchNo, String businessId, String mtchReason, String mtchReasonTxt);

    /**
     * @MethodName: saveBillMergeData
     * @Description: 保存票折合并数据
     * @Author: yangmingrui
     * @Date: 2025/4/7 14:42
     * @param: batchNo 对账批次号
     * @param: result
     * @return: boolean
     */
    boolean saveBillMergeData(String batchNo, List<BillMergeDataDTO> result);

    /**
     * @MethodName: markDeleBatch
     * @Description: 标记删除整个批次
     * @Author: yangmingrui
     * @Date: 2025/4/15 14:38
     * @param: batchNo
     * @param: deleBy
     * @param: markDeleReason
     * @return: boolean
     */
    void markDeleBatch(String batchNo, String deleBy, String markDeleReason);

    /**
     * @MethodName: replaceBatchForm
     * @Description: 替换对账批次对账批次号
     * @Author: yangmingrui
     * @Date: 2025/5/15 10:05
     * @param: batchNo
     * @param: mergeBatchNo
     */
    void replaceBatchForm(String batchNo, String mergeBatchNo);

}
