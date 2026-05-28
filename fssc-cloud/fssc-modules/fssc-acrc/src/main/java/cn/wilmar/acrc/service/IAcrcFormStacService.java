package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.*;
import cn.wilmar.acrc.domain.vo.AutoStacFormVO;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.system.api.domain.CustomerDTO;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.service
 * @description: 赊销客户应收清账申请服务
 * @author: guofeng5
 * @createAt: 2024-02-01 16:38
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-01 16:38
 * @comments: 赊销客户应收清账申请服务
 * @version: V1.0
 */
public interface IAcrcFormStacService {

    /**
     * RV单触发赊销客户应收清账流程
     *
     * @param: rvInfo
     * @return:
     */
    EsbReturnMsg rvInfoTriggerProc(StacReceiveRv rvInfo);

    /**
     * 按业务单号获取流程信息及RV单信息
     *
     * @param: businessId
     * @return:
     */
    AcrcStacForm queryStacFormById(String businessId);

    /**
     * 保存流程信息，包含RV单信息
     *
     * @param oaNodeType OA节点类型
     * @param: proc
     * @param: businessId
     * @param: startProcFlag
     * @return: 2024年2月3日09:24:30
     */
    StacResultMsg saveStacForm(AcrcStacForm proc, String businessId, boolean startProcFlag, String oaNodeType) throws SQLException;

    /**
     * @param: proc
     * @return:
     */
    StacResultMsg saveStacNoDetailForm(AcrcStacFormNotDetail proc, boolean startProcFlag, String oaNodeType);

    /**
     * 按业务单号删除赊销客户应收清账单据信息
     *
     * @param: businessId
     * @param: isSubProc
     * @return:
     */
    void deleteStacFormById(List<String> busIdList);

    /**
     * 1、按业务单号删除RV勾选的应收明细数据
     * 2、更新RV单号对应的清账数据编号
     *
     * @param: businessId
     * @param: subProcBusid
     */
    void deleteStacData(String businessId, String subProcBusid) throws SQLException;

    /**
     * 按业务单号更新附件信息
     *
     * @param: attachInfo
     */
    void updateAttachInfo(String businessId, int attachmentNum);

    boolean updateRvDetailRemarks(List<StacRvDetailDTO> list);

    /**
     * 按业务单号获取清账结果数据
     *
     * @param: businessId
     * @return:
     */
    StacAccountReslutDTO queryStacReslut(String businessId);

    /**
     * 检查需要记录，清账的数据是否符合要求
     *
     * @param: stacForm
     * @return:
     */
    List<String> check(AcrcStacForm stacForm);

    /**
     * 验证客户无明细表单数据
     *
     * @param: stacFormNotDetail
     * @return:
     */
    List<String> checkNoDetail(AcrcStacFormNotDetail stacFormNotDetail);

    /**
     * 检查RV单与应收明细金额是否满足清账条件
     *
     * @param: stacForm
     * @return:
     */
    StacResultDTO checkStacAmount(AcrcStacForm stacForm);

    /**
     * @MethodName: checkStacAmountByPc
     * @Description: 检查RV单与应收明细金额是否满足清账条件
     * @Author: yangmingrui
     * @Date: 2026/3/21 22:37
     * @param: stacForm
     * @return: cn.wilmar.acrc.domain.dto.StacResultDTO
     */
    StacResultDTO checkStacAmountByPc(AcrcStacForm stacForm);

    /**
     * 验证客户无明细表单数据 检查RV单与应收明细金额是否满足清账条件
     *
     * @param: stacForm
     * @return:
     */
    List<StacResultDTO> checkStacNoDetailAmount(AcrcStacFormNotDetail stacFormNotDetail);

    /**
     * 按业务单号检查RV单数据是否符合审批规范
     * 所有的RV单已清账或已维护备注，可审批完成
     *
     * @param: businessId
     * @return:
     */
    String approveCheck(String businessId);

    /**
     * 单据结束时，判断单据是否包含需要关闭的RV单，如包含将公司代码+RV单号拼接回传SAP
     *
     * @param: businessId
     * @return:
     */
    StacRvEmStatus rvStatusCallback(String businessId);

    /**
     * 按销售组织，客户，信贷范围，所属集团，查询SAP未清项
     *
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @param: businessId
     * @return:
     */
    StacResultMsg unpaid(String vkorg, String kunnr, String kkber, String businessId);

    /**
     * @MethodName: unpaidPc
     * @Description: 根据rv单查询未清回款明细数据
     * @Author: yangmingrui
     * @Date: 2026/3/11 21:28
     * @param: rvDetail
     * @return: cn.wilmar.acrc.domain.dto.AcrcStacNoDetailForm
     */
    AcrcStacNoDetailForm unpaidPc(StacFormRvDetail rvDetail);

    /**
     * 按销售组织，客户，信贷范围，所属集团，查询SAP未清项
     *
     * @param: vkorg
     * @param: kunnr
     * @return:
     */
    StacResultMsg unpaidRv(String vkorg, String kunnr, boolean excludeInProc, boolean excludeAutoStac);


    /**
     * @MethodName: unClearVatInfo
     * @Description: sap未清发票信息
     * @Author: yangmingrui
     * @Date: 2026/2/12 16:35
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @return: cn.wilmar.acrc.domain.dto.StacResultMsg
     */
    StacResultMsg unClearVatInfo(String vkorg, String kunnr, String kkber);

    /**
     * 适用于款项合并(该查询rv单去除了自动清账)
     *
     * @param vkorg
     * @param kunnr
     * @param excludeInProc
     * @return
     */
    StacResultMsg unpaidRvForMerge(String vkorg, String kunnr, boolean excludeInProc);

    /**
     * 调用SAP接口，做记账，清账，冲销操作
     *
     * @param: stacForm
     * @return:
     */
    StacResultDTO accountVoucher(AcrcStacForm stacForm);

    StacResultDTO accountVoucherV1(AcrcStacForm stacForm);

    /**
     * 接收到的RV单、应收明细数据，设置toEcc相关字段
     *
     * @param: stacForm
     * @return:
     */
    boolean setToEccInfo(boolean saveDraft, boolean partStac, AcrcStacForm stacForm);

    /**
     * 查询未清项
     *
     * @param: serviceName
     * @param: param
     * @return:
     */
    ReturnMsg callSapUnpaid(String serviceName, UnpaidParam param);

    /**
     * 接收记账、清账凭证信息
     *
     * @param: list
     * @return:
     */
    EsbReturnMsg receiveVoucher(List<StacResult> list);

    /**
     * 按id更新记账，清账凭证信息
     *
     * @param: list
     * @return:
     */
    boolean manualVoucher(ValidateList<StacFormPayVoucherDTO> list);

    /**
     * 将款项合并的RV单信息加入到当前流程
     *
     * @param: rvInfoDTO
     */
    void rvMerge(MergeRvInfoDTO rvInfoDTO);

    /**
     * 取客户结算规则下的业务员应对的销售组织
     *
     * @return:
     */
    List<VkorgDTO> initVkorgInfo();

    /**
     * 按销售组织加载客户，只加载回款明细信息来源为
     *
     * @param: vkorg
     * @return:
     */
    List<CustomerDTO> initKunnr(String vkorg);

    /**
     * 初始化业务类型
     * 共享用户，按ar_qz01_fssc_bustype加载配置的业务类型
     * 企业用户，按ar_qz01_enterprise_bustype加载配置的业务类型
     *
     * @return:
     */
    List<MasterData> initBusinessTypt();

    /**
     * 按RV单中的公司代码生成业务单号
     *
     * @param: rvDetail
     * @return:
     */
    String genStacBusinessId(String businessId, StacFormRvDetail rvDetail);

    /**
     * 将赊销客户应收清账申请表单转换成公共表
     *
     * @param: stacForm
     * @return:
     */
    CommCcpHead convertCommCcpHead(StacFormProc stacForm);

    /**
     * 同一银行流水信息的RV单信息全部接收后，触发流程
     *
     * @param: stacForm
     * @return:
     */
    void triggerStacProc(AcrcStacForm stacForm);

    /**
     * 查询客户无明细表单数据
     *
     * @param: businessId
     * @return:
     */
    AcrcStacFormNotDetailShowDTO queryStacNoDetailFormById(String businessId);

    /**
     * @MethodName: saveRvPayRelation
     * @Description: 保存RV单及付款明细关联关系
     * @Author: yangmingrui
     * @Date: 2024/6/25 15:12
     * @param: stacForm
     * @return: cn.wilmar.acrc.domain.dto.StacResultMsg
     */
    StacResultMsg saveRvPayRelation(AcrcStacForm stacForm);

    /**
     * @MethodName: clearAccount
     * @Description: 清账操作
     * @Author: yangmingrui
     * @Date: 2024/6/25 15:12
     * @param: businessId 单据号
     * @return: cn.wilmar.acrc.domain.dto.StacResultMsg
     */
    StacResultMsg clearAccount(String businessId);

    /**
     * @MethodName: sendStartProcResult
     * @Description: 起流程结果回传SAP
     * @Author: yangmingrui
     * @Date: 2024/7/9 21:33
     * @param: businessId 单据号
     * @return: cn.wilmar.acrc.domain.rfc.StacRvEmStatus
     */
    StacRvEmStatus sendStartProcResult(String businessId);

    /**
     * @MethodName: autoClearAccount
     * @Description: 自动清账逻辑
     * @Author: yangmingrui
     * @Date: 2024/11/15 17:07
     * @param: businessId 单据号
     */
    StacRvEmStatus autoClearAccount(String businessId);

    /**
     * @MethodName: autoClearSaveRelation
     * @Description: 自动清账保存付款明细和rv单关系
     * @Author: yangmingrui
     * @Date: 2024/11/18 21:04
     * @param: list
     */
    void autoClearSaveRelation(String businessId, List<AutoStacFormVO> list);

    /**
     * @MethodName: autoClearSaveRelationV1
     * @Description: 自动清账保存付款明细和rv单关系
     * @Author: yangmingrui
     * @Date: 2026/3/7 10:03
     * @param: businessId
     * @param: list
     */
    void autoClearSaveRelationV1(String businessId, List<AutoStacFormVO> list);


    /**
     * @MethodName: updateTwsHkInvoiceInfo
     * @Description: 更新通威回款发票信息
     * @Author: yangmingrui
     * @Date: 2024/11/22 10:42
     * @param: startDate
     */
    void updateTwsHkInvoiceInfo(Date startDate);

    /**
     * @MethodName: deleteStacGroup
     * @Description: 清账流程批量删除分组
     * @Author: yangmingrui
     * @Date: 2024/11/29 13:10
     * @param: businessId
     * @param: list
     */
    void deleteStacGroup(String businessId, List<String> list) throws SQLException;

    /**
     * @MethodName: isPartStac
     * @Description: 判断是否部分清账
     * @Author: yangmingrui
     * @Date: 2025/1/25 16:48
     * @param: stacForm
     * @return: boolean
     */
    boolean isPartStac(AcrcStacForm stacForm);

    /**
     * @MethodName: handleRvBuzei
     * @Description: 处理RV单凭证行项目
     * @Author: yangmingrui
     * @Date: 2025/2/21 16:59
     * @param: businessId
     */
    void handleRvBuzei(String businessId);

    /**
     * @MethodName: autoMatchRvForJob
     * @Description: job自动匹配RV单和未清明细
     * @Author: yangmingrui
     * @Date: 2025/5/16 15:25
     * @param: businessId
     */
    void autoMatchRvForJob(String businessId);

    /**
     * @MethodName: autoMatchRvUnPaid
     * @Description: 自动匹配RV单和未清明细
     * @Author: yangmingrui
     * @Date: 2025/5/16 15:25
     * @param: businessId
     * @return: boolean
     */
    boolean autoMatchRvUnPaid(String businessId) throws Exception;

    /**
     * @MethodName: accountClearAtWaitNode
     * @Description: 等待节点清账逻辑
     * @Author: yangmingrui
     * @Date: 2025/5/17 22:24
     * @param: businessId
     */
    void accountClearAtWaitNode(String businessId) throws Exception;

    /**
     * @MethodName: endStacWaitNode
     * @Description: 结束清账等待节点
     * @Author: yangmingrui
     * @Date: 2025/5/21 13:49
     * @param: businessId
     * @param: isFocPool
     */
    void endStacWaitNode(String businessId, String isFocPool) throws Exception;

    /**
     * @MethodName: queryFundsMergeData
     * @Description: 查询款项合并数据
     * @Author: yangmingrui
     * @Date: 2025/7/11 15:22
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormRvDetail>
     */
    List<StacFormRvDetail> queryFundsMergeData(StacRvMergeFilter filter);

    /**
     * @MethodName: fundsMerge
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/7/14 9:35
     * @param: rvInfoDTO
     */
    String fundsMerge(MergeRvInfoDTO rvInfoDTO);

    /**
     * @MethodName: receiveStacAccountResult
     * @Description: 接收记账引擎记账返回结果
     * @Author: yangmingrui
     * @Date: 2025/12/7 11:19
     * @param: data
     * @return: boolean
     */
    boolean receiveStacAccountResult(PushBussSysDataDto data);

    /**
     * @MethodName: checkGroupAmt
     * @Description: 校验分组内金额是否一致
     * @Author: yangmingrui
     * @Date: 2026/2/2 16:01
     * @param: stacForm
     * @return: java.lang.String
     */
    String checkGroupAmt(AcrcStacFormNotDetail stacForm);

    /**
     * @MethodName: checkPcData
     * @Description:
     * @Author: yangmingrui
     * @Date: 2026/3/14 14:40
     * @param: stacForm
     * @return: java.lang.String
     */
    String checkPcData(AcrcStacFormNotDetail stacForm);

    /**
     * @MethodName: getBusinessType
     * @Description: 获取业务类型
     * @Author: yangmingrui
     * @Date: 2026/2/2 16:01
     * @param: rvDetails
     * @return: java.lang.String
     */
    String getBusinessType(List<StacFormRvDetail> rvDetails);

}
