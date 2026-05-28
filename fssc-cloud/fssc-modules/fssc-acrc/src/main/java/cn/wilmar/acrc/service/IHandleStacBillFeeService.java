package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @Description:处理账扣费用服务类
 * @Author: xinpu
 * @Date: 2026-03-02 15:08
 * @Version: v1.0
 **/
public interface IHandleStacBillFeeService {
    /**
     * @Description 创建账扣费用流程
     * @param data 业务数据
     * @return java.lang.String 业务单号
     */
    String createForm(StacBillFeeDto data);

    /**
     * @Description 根据业务单号查询账扣费用行项目数据
     * @param businessId 业务单号
     * @param dataType 查询的数据类型
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormBillFeeItems>
     */
    List<StacFormBillFeeItem> queryItems(String businessId, String dataType, Map<String, MultiVauleFilterVo> filter);

    /**
     * @Description 处理账扣费用初始记账
     * @param businessId 业务单号
     * @return boolean
     */
    boolean handleMqInitAcct(String businessId);

    /**
     * @Description 处理账扣费用最终记账清账
     * @param businessId 业务单号
     * @return boolean
     */
    boolean handleMqFinalAcctAndClear(String businessId);

    /**
     * @Description 处理账扣费用调整凭证记账（业务确认费用/确认差异节点提交时触发）
     * <p>符合以下任一条就生成调整凭证：</p>
     * <ul>
     *   <li>存在扣款类型修改的行项目（deductionType != initDeductionType）</li>
     *   <li>存在已拆分行项目（hasSplit = 1）对应的原始行</li>
     * </ul>
     *
     * @param businessId 业务单号
     * @return boolean
     */
    boolean handleMqAdjustAcct(String businessId);

    /**
     * @Description 导出账扣费用行项目数据
     * @param response 响应
     * @param businessId 业务单号
     * @param body  请求数据 含导出勾选数据和导出列
     */
    void exportItems(HttpServletResponse response, String businessId, String dataType, StacFormBillFeeItemExportDto body);

    String createDraft(StacBillFeeDto data);

    /**
     * @Description 上传账扣费用拆分行数据
     * @param itemList 行数据
     */
    void deleteItems(List<StacFormBillFeeItem> itemList);

    /**
     * @Description 新增和保存行数据
     * @param itemList 行数据
     */
    void saveOrUpdateItems(List<StacFormBillFeeItem> itemList);

    /**
     * @Description 根据过滤条件查询合同条款清单
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.ContractTermDetailDTO>
     */
    List<ContractTermDetailDTO> queryContractTerm(ContractTermFilterVO filter);

    /**
     * @Description 查看合同条款详情
     * @param orderId 内部审批单号
     * @param contractTermsId 合同条款编号
     * @param contractTermsSubId 合同条款附加编号
     * @return cn.wilmar.acrc.domain.dto.ContractTermDetailDTO
     */
    ContractTermDetailDTO showContractTermDetail(String orderId, String contractTermsId, String contractTermsSubId);

    /**
     * @Description 查询活动单和基本促销费
     * @param filterVo 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.BillDiscountApplyFormInfoDto>
     */
    List<BillDiscountApplyFormInfoDto> queryActAndCbpaData(BillDiscountApplyFormVO filterVo);

    /**
     * @Description 根据：销售组织，事业部，客户查询可关联对账批次
     * @param saleOrg 业务部门
     * @param bu 事业部
     * @param cust 客户
     * @return java.util.List<cn.wilmar.acrc.domain.vo.StacAcrcBatchVo>
     */
    List<StacFeeAcrcBatchVo> queryAcctBatchData(String saleOrg, String bu, String cust);

    /**
     * @Description 启动减项差异处理流程
     * @param businessId 业务单号
     * @param data 业务数据
     * @return java.lang.Boolean
     */
    Boolean startReductionDiffProc(String businessId, StacFeeReductionDiffDto data);

    /**
     * @Description 生成报销单草稿
     * @param businessId 业务单号
     * @param data 业务数据
     * @return java.lang.String 报销单草稿Url地址
     */
    String saveReimburse(String businessId, ReimburseDataVO data);

    /**
     * @Description 关联报销校验
     * @param businessId 业务单号
     * @param checkItem 费用行项目数据
     */
    void checkRelateReimburse(String businessId, StacFormBillFeeItem checkItem);

    /**
     * @Description 查询EPM可关联报销单数据
     * @param businessId 业务单号
     * @param item 当前费用行项目数据（提供公司编码、凭证号等查询条件）
     * @return java.util.List<cn.wilmar.acrc.domain.vo.EpmReimburseVo>
     */
    List<EpmReimburseVo> queryEpmRelateReimburseList(String businessId, StacFormBillFeeItem item);

    /**
     * @Description 暂扣款数据校验
     * @param businessId 业务单号
     */
    Boolean checkTempDeduction(String businessId);

    /**
     * @Description 返利达成坎级校验
     * @param businessId 业务单号
     */
    Boolean checkRebateLevel(String businessId);

    /**
     * @Description 确定合同条款
     * @param itemId 行项目ID
     * @param termItem 合同条款数据
     * @return java.lang.String
     */
    String confirmContractTerm(Long itemId, ContractTermDetailConfirmDTO termItem);

    /**
     * @Description 查询合同条款坎级清单
     * @param item 行项目数据
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO>
     */
    List<RebateAchievementDataDTO> queryContractTermLevel(StacFormBillFeeItem item);

    /**
     * @Description 确定返利达成坎级接口
     * @param itemId 行项目ID
     * @param data 返利达成坎级数据
     * @return java.lang.String
     */
    String confirmRebateAchievement(Long itemId, RebateAchievementDataDTO data);

    /**
     * @Description 确定活动单
     * @param itemId 行项目ID
     * @param actItemList 活动单数据
     * @return java.lang.String
     */
    String confirmAct(Long itemId, List<BillDiscountApplyFormInfoDto> actItemList);

    /**
     * @Description 报销按钮校验接口
     * @param businessId 业务单号
     * @param items 行项目数据
     * @return cn.wilmar.acrc.domain.StacFormBillFeeItem
     */
    List<StacFormBillFeeItem> checkReimburseData(String businessId, List<StacFormBillFeeItem> items);

    /**
     * @Description 确定关联报销接口
     * @param itemId 行项目ID
     * @param epmReimburseList 报销单数据
     * @return java.lang.String
     */
    String saveRelateReimburse(Long itemId, List<EpmReimburseVo> epmReimburseList);

    /**
     * @Description 根据行项目id查询报销单信息
     * @param itemId 行项目ID
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormBillReimbRelation>
     */
    List<DiffFormBillReimbRelation> getReimburseInfor(Long itemId);

    /**
     * @Description 删除已关联报销单接口
     * @param items 已关联报销单数据清单
     * @return java.lang.String
     */
    String deleteRelateReimburse(List<DiffFormBillReimbRelation> items);

    /**
     * @Description 查询待关联返还接口
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DiffFormBillReimbRelation>
     */
    List<StacFormBillFeeItem> queryToRelateReturnList(String businessId, List<StacFormBillFeeItem> items, String bu, String relateBid);

    /**
     * @Description 确定关联返还数据接口
     * @param businessId 业务单号
     * @param data 关联返还数据
     * @return java.lang.String
     */
    String relateReturnConfirm(String businessId, StacFeeRelateReturnDto data);

    /**
     * @Description 查询已关联数据清单接口
     * @param item 行项目数据
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DiffFormFeeAssociation>
     */
    List<DiffFormFeeAssociation> queryRelatedReturnList(StacFormBillFeeItem item);

    /**
     * @Description 删除已关联返还数据接口
     * @param items 已关联返还数据
     * @return java.lang.String
     */
    String deleteRelateReturn(List<DiffFormFeeAssociation> items);

    /**
     * @Description 01业务（确认&处理费用）同意时校验接口
     * @param businessId 业务单号
     * @return java.lang.String
     */
    Boolean checkAgree(String businessId);

    /**
     * @Description 01-1业务（确认费用）节点提交时校验接口
     * <pre>
     * 校验范围：
     * 1、扣款类型必填，不允许存在暂扣（未匹配）；
     * 2、扣款类型=非合同费用 或 （合同费用 且 合同条款费用分类=合约内标准），必须选择ACT单号；
     * 3、费用类型必填，费用类型=直销费用时大类、中类必填；
     * 4、扣款类型=合同费用时，合同条款编号必填；
     * 5、附件校验（有条件返利需人工确认、押金保证金）。
     * </pre>
     * @param businessId 业务单号
     * @return java.lang.Boolean
     */
    Boolean checkConfirmFee(String businessId);

    /**
     * @Description 01-2业务（处理费用）节点提交时校验接口
     * <pre>
     * 校验范围：
     * 1、扣款类型≠押金/保证金 且 ≠手续费时，处理方式必填；
     * 2、扣款类型=错扣时，关联错扣审批单号必填；
     * 3、扣款类型=退货红字时，关联对账批次号必填；
     * 4、处理方式=报销时，关联核销单号必填，解决金额必须=扣费金额/拆分金额；
     * 5、处理方式=报销 且 关联核销单号中支付方式=开具红字发票时，特殊红字单号必填；
     * 6、处理方式=结算单返还时，待关联金额必须为 0。
     * </pre>
     * @param businessId 业务单号
     * @return java.lang.Boolean
     */
    Boolean checkHandleFee(String businessId);

    /**
     * @Description 接收记账引擎记账凭证信息
     * @param data 记账凭证信息
     * @return boolean
     */
    boolean receiveContractWriteOffResult(PushBussSysDataDto data);

    /**
     * @Description 查询单据可发起扣费差异流程的账扣费用数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormBillFeeItem>
     */
    List<StacFormBillFeeItem> queryReductionDiffBillFeeData(String businessId);

    /**
     * @Description 校验扣费差异流程的账扣费用数据
     * @param items 账扣费用数据
     * @return java.lang.Boolean
     */
    Boolean checkReductionDiffData(List<StacFormBillFeeItem> items);

    /**
     * @Description 查询业务表头
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.domain.StacFormBillFeeHead
     */
    StacFormBillFeeHead queryBusHead(String businessId);

    /**
     * @Description 账扣费用拆分校验
     * @param checkType 校验类型
     * @param item 行项目数据
     * @return java.lang.Boolean
     */
    Boolean checkSplit(String checkType, StacFormBillFeeItem item);

    /**
     * @Description 确认关联对账批次
     * @param itemId 行项目ID
     * @param acctBatchData 对账批次数据
     * @return java.lang.Boolean
     */
    Boolean confirmAcctBatch(Long itemId, List<StacFeeAcrcBatchVo> acctBatchData);

    /**
     * @Description 删除账扣费用行的合同条款
     * @param itemId 行项目ID
     * @return java.lang.String
     */
    String deleteContractTerm(Long itemId);

    /***
     * @Description 删除关联对账批次
     * @param itemId 行项目ID
     * @return java.lang.String
     */
    Boolean deleteAcctBatch(Long itemId);

    /**
     * @Description 批量发起特殊红字流程，并根据条件自动赋值处理方式
     * @param items 勾选的费用行列表
     * @return java.lang.String
     */
    String startCreditInvoice(List<StacFormBillFeeItem> items);

    /**
     * @Description 删除关联特殊红字单号，若全部删除则自动清空处理方式
     * @param itemId 行项目ID
     * @return java.lang.String
     */
    String deleteCreditInvoice(Long itemId);

    /**
     * @Description 接收SAP返回的错扣暂扣款清账结果，回写清账凭证号至行项目及关联返还数据
     * @param input SAP返回的清账结果行项目列表
     * @return ClearResultReturnMsg 处理结果报文
     */
    EsbReturnMsg receiveStacBillFeeClearResult(List<VbelnItemDTO> input);
}