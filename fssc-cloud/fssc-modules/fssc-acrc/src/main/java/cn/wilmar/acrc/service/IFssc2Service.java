package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.*;

import java.util.List;

/**
 * @author zhouming
 * @version V1.0
 * @Project fssc-cloud
 * @Package cn.wilmar.flowable.service
 * @InterfaceName IFssc2Service
 * @description FSSC2相关接口
 * @date 2024年8月14日 09:04
 */
public interface IFssc2Service {

    /**
     * 查询活动单和基本促销费申请单详情及明细
     *
     * @param filterVo 查询条件
     * @return: List<BillDiscountApplyFormInfoDto>
     * @author: zhanliangliang
     * @time: 2025/8/21 10:28
     */
    List<BillDiscountApplyFormInfoDto> getBillDiscountApplyFormInfo(BillDiscountApplyFormVO filterVo);

    /**
     * @param filterVo 活动单列表条件
     * @return java.lang.String
     * @description 获取数据状态描述
     * @author zhoum
     * @date 2024-09-11 13:25
     */
    AcrcActCbpaInfoDTo getActCbpaInfo(ActCbpaInfoFilterVo filterVo);

    /**
     * @param dType     明细类型
     * @param actCbpaId ACT/CBPA单号
     * @param billNo    明细编号
     * @return java.lang.String
     * @Description 获取数据状态描述
     * @author xinpu
     * @date 2024-09-11 13:25
     */
    AcrcActInfoDTO getActDetailInfo(String dType, String actCbpaId, String billNo);

    /**
     * @MethodName: getRelatedReturnInfo
     * @Description: 获取关联返还信息
     * @Author: yangmingrui
     * @Date: 2024/12/18 13:41
     * @param: businessId 当前单据号
     * @param: vkorg 销售组织
     * @param: bu 事业部
     * @param: cust 客户
     * @return: cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO
     */
    Fssc2RelatedReturnDataDTO getRelatedReturnInfo(String businessId, String vkorg, String bu, String cust);

    /**
     * @MethodName: queryMaterialGrossProfit
     * @Description: 查询物料毛利信息
     * @Author: yangmingrui
     * @Date: 2024/12/23 18:02
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.MaterialGrossProfitDTO>
     */
    List<MaterialGrossProfitDTO> queryMaterialGrossProfit(MaterialGrossProfitFilterVO filter);

    /**
     * @MethodName: updateMaterialGrossProfit
     * @Description: 更新物料毛利占用信息
     * @Author: yangmingrui
     * @Date: 2024-12-23 21:49:53
     * @param: list
     * @return: boolean
     */
    boolean updateMaterialGrossProfit(List<MaterialGrossProfitOccupationVO> list);

    /**
     * @MethodName: queryBillDiscountMergeRule
     * @Description: 查询票折合并规则
     * @Author: yangmingrui
     * @Date: 2024/12/23 18:02
     * @param: vkorg 销售组织
     * @param: bu 事业部
     * @param: kunnr 客户
     * @param: formType 单据类型
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.BillDiscountMergeRuleDTO>
     */
    List<BillDiscountMergeRuleDTO> queryBillDiscountMergeRule(String vkorg, String bu, String kunnr, String formType);

    /**
     * @MethodName: queryContractTermDetail
     * @Description: 查询合同条款明细
     * @Author: yangmingrui
     * @Date: 2025/7/15 17:46
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ContractTermDetailDTO>
     */
    List<ContractTermDetailDTO> queryContractTermDetail(ContractTermFilterVO filter);

    /**
     * @MethodName: createContractTermForm
     * @Description: 创建合同条款（计提、调整、冲销）流程
     * @Author: yangmingrui
     * @Date: 2025/7/17 20:56
     * @return: cn.wilmar.acrc.api.domain.Fssc2ReturnMessage
     */
    Fssc2ReturnMessage createContractTermForm(TBpmContractTermFormVO formVo);

    /**
     * 获取费用投入小类
     *
     * @param year              年
     * @param littleCostTypeTxt 费用投入小类名称
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2025/8/18 10:45
     */
    List<MasterData> getLittleCostType(String year, String littleCostTypeTxt);

    /**
     * @MethodName: getLittleCostTypeList
     * @Description: 获取费用投入小类清单
     * @Author: yangmingrui
     * @Date: 2026/2/28 16:31
     * @param: year
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.KmisCostTypeDTO>
     *
     */
    List<KmisCostTypeDTO> getLittleCostTypeList(String year);

    /**
     * @MethodName: getLittleCostTypeListByYears
     * @Description: 批量年份一次查询费用投入小类清单，避免多次 HTTP 请求
     * @param: years 年份列表
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.KmisCostTypeDTO>
     */
    List<KmisCostTypeDTO> getLittleCostTypeListByYears(List<String> years);

    /**
     * 创建营销费用报销流程
     *
     * @param formVo 表单参数
     * @return: cn.wilmar.acrc.api.domain.Fssc2ReturnMessage
     * @author: zhanliangliang
     * @time: 2025/8/18 15:51
     */
    Fssc2ReturnMessage createMarketingReimbForm(Fssc2ProcessFormVO formVo);

    /**
     * 查询营销费用报销单详情及明细
     *
     * @param billBusinessIds 营销费用报销单业务编号
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.BillDiscountReimbFormInfoDTO>
     * @author: zhanliangliang
     * @time: 2025/8/22 15:00
     */
    List<BillDiscountReimbFormInfoDTO> getBillDiscountReimbFormInfo(List<String> billBusinessIds);

    /**
     * @MethodName: queryContractAccrueInfo
     * @Description: 查询合同条款计提信息
     * @Author: yangmingrui
     * @Date: 2025/10/28 9:47
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: bu 事业部
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ContractTermItemDTO>
     */
    List<ContractTermItemDTO> queryContractAccrueInfo(String vkorg, String kunnr, String bu);

    /**
     * @MethodName: queryContractDeductList
     * @Description: 查询2.0合同扣费记录
     * @Author: yangmingrui
     * @Date: 2025/11/25 9:45
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ContractTermQcDTO>
     */
    List<ContractTermQcDTO> queryContractDeductList(Fssc2ContractDeductionFilterVO filter);

    /**
     * @MethodName: syncCcp2ContractReport
     * @Description: 同步Ccp2合同报表数据
     * @param: vkorg 销售组织
     *  @param: sysList 系统列表
     */
    List<AcrcRptContractDeductionRecord> getCcp2ContractReport(String vkorg, List<String> sysList);

    /**
     * @MethodName: getAccountDeductionForm
     * @Description: 查询EPM可关联报销单数据
     * @param: filter 查询条件（公司编码、凭证号、凭证行项目号、财年）
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.EpmAccountDeductionFormDTO>
     */
    List<EpmAccountDeductionFormDTO> getAccountDeductionForm(EpmAccountDeductionFormFilterVO filter);

}
