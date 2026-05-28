package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO;
import cn.wilmar.acrc.domain.dto.ContractTermDetailDTO;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.RuleResultMsg;
import cn.wilmar.acrc.domain.vo.DiffBillVo;
import cn.wilmar.acrc.domain.vo.HandleReductionDiffVO;
import cn.wilmar.acrc.domain.vo.ReimburseDataVO;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.system.api.domain.SapIdocStatusData;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @Description: 票折流程处理接口
 * @Author: xinpu
 * @Date: 2024-12-11 8:33
 * @Version: v1.0
 **/
public interface IHandleBillItemService {
    /**
     * @Description 票折流程初始化下拉框数据
     * @return java.util.Map<java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>
     * @Author xinpu
     * @Date 2024-12-17 2:50
     */
    Map<String, List<DicDataDto>> pageInitData();

    /**
     * @MethodName: triggerDiffInitData
     * @Description: 触发扣费差异审批弹窗下拉框选项
     * @Author: yangmingrui
     * @Date: 2025/10/22 20:13
     * @param: item
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>
     */
    Map<String, List<DicDataDto>> triggerDiffInitData(DiffFormBillItem item);

    /**
     * @Description 创建票折流程
     * @param data 票折流程数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-17 2:50
     */
    boolean createForm(DiffBillVo data);

    /**
     * @Description 删除差异数据拆分行
     * @param ids 拆分行id集合
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-17 4:44
     */
    boolean deleteSplitItem(Long[] ids);

    /**
     * @Description 保存和更新票折差异数据
     * @param businessId 业务单号
     * @param items 差异数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-17 3:15
     */
    boolean saveOrUpdateItemData(String businessId, ValidateList<DiffFormBillItem> items);

    /**
     * @Description 取消行项目
     * @param data 行项目数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-17 3:16
     */
    boolean handleItemCancel(ValidateList<DiffFormBillItem> data);

    /**
     * @Description 恢复行项目
     * @param ids 行项目id集合
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-17 3:16
     */
    boolean restoreItemStatus(Long[] ids);

    /**
     * @Description 查询差异数据
     * @param businessId 业务单号
     * @param dataHandleType 数据处理类型;1-待确认和0-已取消
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormBillItem>
     * @Author xinpu
     * @Date 2024-12-17 3:21
     */
    List<DiffFormBillItem> getItemList(String businessId, int dataHandleType);

    /**
     * @Description 验证差异数据
     * @param businessId 业务单号
     * @param checkReSettlement 是否校验重出结算
     * @Author xinpu
     * @Date 2024-12-17 3:21
     */
    void confirmDifferencesItemData(String businessId, boolean checkReSettlement);

    /**
     * @MethodName: checkConfirmRebate
     * @Description: 确认返利节点校验
     * @Author: yangmingrui
     * @Date: 2025/11/10 13:34
     * @param: businessId
     */
    void checkConfirmRebate(String businessId);

    /**
     * @MethodName: checkHandleDiffData
     * @Description: 验证处理差异数据
     * @Author: yangmingrui
     * @Date: 2025/11/10 14:46
     * @param: businessId
     */
    void checkHandleDiffData(String businessId);

    /**
     * @MethodName: checkFsscApprove
     * @Description: 共享审核节点校验
     * @Author: yangmingrui
     * @Date: 2026/1/27 8:45
     * @param: businessId
     */
    void checkFsscApprove(String businessId);

    /**
     * @Description 导出差异明细数据
     * @param response 响应对象
     * @param businessId 业务单号
     * @param dataHandleType 数据处理类型;1-待确认和0-已取消
     * @param cols 表格列集合
     * @Author xinpu
     * @Date 2025-01-06 14:09
     */
    void exportItemData(HttpServletResponse response, String businessId, int dataHandleType, List<TableColumn> cols);

    /**
     * @Description 处理mq票折借贷项-仅供BillLoanItemConsumer调用
     * @param businessId 业务单号
     * @return boolean
     * @Author xinpu
     * @Date 2025-02-19 13:23
     */
    boolean handleMqBillLoanItem(String businessId);

    /**
     * @Description 处理mq物料分摊-仅供BillAutoShareMrtlConsumer调用
     * @param businessId 业务单号
     * @return boolean
     * @Author xinpu
     * @Date 2025-02-19 13:23
     */
    boolean handleMqAutoShareMrtl(String businessId);

    /**
     * @MethodName: handleNoModifySettlement
     * @Description: 处理差异承担方为客户承担-不改结算
     * @Author: yangmingrui
     * @Date: 2025/3/3 13:55
     * @param: items
     * @return: boolean
     */
    void handleNoModifySettlement(List<DiffFormBillItem> items);

    /**
     * @MethodName: createContractTermForm
     * @Description: 触发合同条款冲销流程
     * @Author: yangmingrui
     * @Date: 2025/7/19 17:26
     * @param: businessId
     * @return: cn.wilmar.acrc.api.domain.Fssc2ReturnMessage
     */
    Fssc2ReturnMessage createContractTermForm(String businessId);

    /**
     * @MethodName: queryReductionItem
     * @Description: 查询扣费差异审批行项目数据
     * @Author: yangmingrui
     * @Date: 2025/7/21 21:51
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormBillItem>
     */
    List<DiffFormBillItem> queryReductionItem(String businessId);

    /**
     * @MethodName: startReductionDiffProc
     * @Description: 启动扣费差异审批流程
     * @Author: yangmingrui
     * @Date: 2025-7-22 14:16:28
     * @param: businessId
     * @param: data
     * @return: boolean
     */
    boolean startReductionDiffProc(String businessId, HandleReductionDiffVO data);

    /**
     * @MethodName: handleMqBillAccountItem
     * @Description: 票折等待节点处理记账及合同条款冲销
     * @Author: yangmingrui
     * @Date: 2025-8-21 16:35:38
     * @param: businessId
     * @return: boolean
     */
    boolean handleMqBillAccountItem(String businessId);

    /**
     * @MethodName: convertBillAccountData
     * @Description: 转换票折记账明细数据
     * @Author: yangmingrui
     * @Date: 2025/8/21 16:56
     * @param: businessId
     * @return: boolean
     */
    boolean convertBillAccountData(String businessId);

    /**
     * @MethodName: handleContractWriteOff
     * @Description: 合同条款冲销接口
     * @Author: yangmingrui
     * @Date: 2025/8/20 21:18
     * @param: businessId
     * @return: boolean
     */
    boolean handleContractWriteOff(String businessId);

    /**
     * @MethodName: updateContractWriteOffResult
     * @Description: 更新合同条款冲销结果
     * @Author: yangmingrui
     * @Date: 2025-8-19 21:58:04
     * @param: result
     * @return: boolean
     */
    boolean updateContractWriteOffResult(List<SapIdocStatusData> result);

    /**
     * @MethodName: receiveContractWriteOffResult
     * @Description: 从记账引擎接收合同条款冲销记账凭证信息
     * @Author: yangmingrui
     * @Date: 2025/11/3 16:30
     * @param: data
     * @return: boolean
     */
    boolean receiveContractWriteOffResult(PushBussSysDataDto data);

    /**
     * @MethodName: checkReimburse
     * @Description: 关联报销校验
     * @Author: yangmingrui
     * @Date: 2025/8/26 14:29
     * @param: checkType
     * @param: itemList
     * @return: java.lang.String
     */
    String checkReimburse(String checkType, List<DiffFormBillItem> itemList);

    /**
     * @MethodName: confirmReimburse
     * @Description: 确认报销接口
     * @Author: yangmingrui
     * @Date: 2025/8/28 15:01
     * @param: businessId
     * @param: data
     * @return: boolean
     */
    Fssc2ReturnMessage confirmReimburse(String businessId, ReimburseDataVO data);

    /**
     * @MethodName: getOrderTypeDataByBillItem
     * @Description: 获取行项目可选的订单原因和业务员因
     * @Author: yangmingrui
     * @Date: 2025/9/22 18:01
     * @param: billItem
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgLoanBusinessReason>
     */
    List<CfgLoanBusinessReason> getOrderTypeDataByBillItem(DiffFormBillItem billItem);

    /**
     * @MethodName: showContractTermDetail
     * @Description: 显示合同条款明细
     * @Author: yangmingrui
     * @Date: 2025/10/16 21:31
     * @param: billItem
     * @return: cn.wilmar.acrc.domain.dto.ContractTermDetailDTO
     */
    ContractTermDetailDTO showContractTermDetail(DiffFormBillItem billItem);

    /**
     * @MethodName: setBillProcField
     * @Description: 设置流程流转字段
     * @Author: yangmingrui
     * @Date: 2025/10/19 15:58
     * @param: businessId
     */
    void setBillProcField(String businessId, String node);

    /**
     * @MethodName: handleBillReimburseProc
     * @Description: 处理票折报销单取消流程
     * @Author: yangmingrui
     * @Date: 2025/10/24 13:45
     * @param: fssc2ReimbInfo
     * @return: boolean
     */
    boolean handleBillReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo);

    /**
     * @MethodName: verifyReductionDiffItem
     * @Description: 触发扣费差异审批校验
     * @Author: yangmingrui
     * @Date: 2025/10/30 9:35
     * @param: items
     * @return: boolean
     */
    RuleResultMsg verifyReductionDiffItem(List<DiffFormBillItem> items);

    /**
     * @MethodName: verifyRelateReturnItem
     * @Description: 关联返还校验
     * @Author: yangmingrui
     * @Date: 2025/12/2 22:07
     * @param: items
     * @return: cn.wilmar.acrc.domain.dto.RuleResultMsg
     */
    RuleResultMsg verifyRelateReturnItem(List<DiffFormBillItem> items);

    /**
     * @MethodName: fillContractInfo
     * @Description: 填充合同条款信息
     * @Author: yangmingrui
     * @Date: 2025/10/30 9:35
     * @param: item
     * @return: boolean
     */
    boolean fillContractInfo(DiffFormBillItem item);

    /**
     * @MethodName: handleDeductRecords
     * @Description: 处理扣费记录
     * @Author: yangmingrui
     * @Date: 2025-11-26 21:12:33
     * @param: businessId
     * @return: void
     */
    void handleDeductRecords(String businessId);

    /**
     * @MethodName: getLittleCostType
     * @Description: 获取费用投入小类
     * @Author: yangmingrui
     * @Date: 2025-12-9 10:14:36
     * @param: year
     * @param: littleCostTypeTxt
     * @return: java.util.List<cn.wilmar.acrc.domain.MasterData>
     */
    List<MasterData> getLittleCostType(String year, String littleCostTypeTxt);

    /**
     * @MethodName: getReimbUrl
     * @Description: 获取报销单URL
     * @Author: yangmingrui
     * @Date: 2025/12/15 15:45
     * @param: reimbBusinessId
     * @return: java.lang.String
     */
    String getReimbUrl(String reimbBusinessId, String type);

    /**
     * @MethodName: sendMsgAdjustContractDeduct
     * @Description: 发送修正合同扣费消息
     * @Author: yangmingrui
     * @Date: 2025/12/23 20:16
     * @param: businessId
     * @return: void
     */
    void sendMsgAdjustContractDeduct(String businessId);

    /**
     * @MethodName: adjustContractDeduct
     * @Description: 修正合同扣费
     * @Author: yangmingrui
     * @Date: 2025/12/23 20:16
     * @param: businessId
     * @return: boolean
     */
    boolean adjustContractDeduct(String businessId);

    /**
     * @MethodName: findReimbLoanList
     * @Description: 查询报销用借贷项信息
     * @Author: yangmingrui
     * @Date: 2025/12/28 16:15
     * @param: businessId
     * @param: relateList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.BrcrCostDetailDTO>
     */
    List<BrcrCostDetailDTO> findReimbLoanList(String businessId, List<DiffFormBillReimbRelation> relateList);

    /**
     * @MethodName: handleOriginalItemResolvedFlag
     * @Description: 处理原始行项目解决标识
     * @Author: yangmingrui
     * @Date: 2026-1-5 14:45:54
     * @param: businessId
     * @return: boolean
     */
    boolean handleOriginalItemResolvedFlag(String businessId);

    /**
     * @MethodName: checkFlowEvent
     * @Description: 流程校验
     * @Author: yangmingrui
     * @Date: 2026/1/8 21:54
     * @param: businessId
     * @param: action
     * @return: java.lang.String
     */
    String checkFlowEvent(String businessId, String action);

    /**
     * @MethodName: checkSplit
     * @Description: 拆分校验
     * @Author: yangmingrui
     * @Date: 2026/1/11 9:51
     * @param: item
     * @return: java.lang.String
     */
    String checkSplit(String checkType, DiffFormBillItem item);

    /**
     * @MethodName: checkSplit
     * @Description: 拆分校验
     * @Author: yangmingrui
     * @Date: 2026/1/11 9:51
     * @param: item
     * @return: java.lang.String
     */
    String checkSplitAmount(DiffFormBillItem item);

    /**
     * @MethodName: workflowComplete
     * @Description: 审批完成处理
     * @Author: yangmingrui
     * @Date: 2026/1/26 14:29
     * @param: businessId
     * @return: boolean
     */
    boolean workflowComplete(String businessId);

    /**
     * @MethodName: getKkberForAllocOutside
     * @Description: 分摊物料批次外信贷范围获取
     * @Author: yangmingrui
     * @Date: 2026/3/2 18:25
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.DicDataDto>
     *
     */
    List<DicDataDto> getKkberForAllocOutside(String businessId);

}