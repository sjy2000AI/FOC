package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.domain.dto.SpreadValidationResultDto;
import cn.wilmar.acrc.domain.vo.SpreadVo;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import com.ruoyi.common.core.domain.R;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @Description: 价差处理服务
 * @Author: xinpu
 * @Date: 2024-01-30 17:31
 * @Version: v1.0
 **/
public interface IHandleSpreadService {
    /**
     * @Description 新建价差数据
     * @param data 入参
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-01-30 17:32
     */
    boolean createForm(@NotNull SpreadVo data) throws Exception;

    /**
     * @Description 重新提交价差数据
     * @param businessId 业务单号
     * @return boolean
     * @Author xinpu
     * @Date 2024-01-30 18:49
     */
    boolean reSubmitForm(String businessId);

    /**
     * @Description 根据业务单号删除价差数据
     * @param businessId 业务单号
     * @Author xinpu
     * @Date 2024-03-02 14:20
     */
    boolean deleteByBusinessId(String businessId);

    /**
     * @Description 转换借贷项SO数据
     * @param businessId 业务单号
     * @return boolean 是否处理完成
     * @Author xinpu
     * @Date 2024-01-30 18:50
     */
    R generateSoData(String businessId);

    /**
     * @Description 处理mq价差借贷项-仅供SpreadLoanItemConsumer调用
     * @param businessId 业务单号
     * @return void
     * @Author xinpu
     * @Date 2024-07-18 17:35
     */
    boolean handleMqSpreadLoanItem(String businessId);

    /**
     * @Description 转换差异数据
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-05-20 16:35
     */
    R generateProcData(String businessId);

    /**
     * @Description 计算价差表头金额
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.api.domain.DiffFormBatchHead
     * @Author xinpu
     * @Date 2024-03-22 11:08
     */
    DiffFormBatchHead countSpreadAmount(String businessId);

    /**
     * @Description 校验页面编辑字段的只读控制
     * @param businessId 业务单号
     * @return java.util.Map<java.lang.String, java.lang.Boolean>
     * @Author xinpu
     * @Date 2024-04-22 16:16
     */
    Map<String, Boolean> checkDisabled(String businessId);

    /**
     * @Description 根据销售组织，事业部，客户编码查询对账规则
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param cust 客户编码
     * @return cn.wilmar.acrc.api.domain.AcrcRuleForm
     * @Author xinpu
     * @Date 2024-04-26 11:24
     */
    AcrcRuleForm searchRuleForm(String vkorg, String bu, String cust);

    /**
     * @Description 流程结束前校验
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-05-30 15:49
     */
    R<SpreadValidationResultDto> verifyProcData(String businessId, List<DiffFormSpreadRppi> rppiList);

    /**
     * @Description 查询业务表头数据
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.api.domain.DiffFormBatchHead
     * @Author xinpu
     * @Date 2024-06-17 9:42
     */
    DiffFormBatchHead searchDiffFormBatchHead(String businessId);

    /**
     * @Description 是否必须rppi关系 不再取配置表，都必须关联-xinpu20260105
     * @param head 业务表头数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-06-07 14:07
     */
    public boolean isMustRppiRelation(CommCcpHead head);

    /**
     * @Description 根据业务产后初始化页面下拉选项
     * @param businessId 业务单号
     * @return java.util.Map<java.lang.String,java.util.List<cn.wilmar.acrc.domain.dto.DicDataDto>>
     * @Author xinpu
     * @Date 2024-11-06 8:29
     */
    Map<String, Object> initPageData(String businessId);

    /**
     * @MethodName: handleSpreadResettlement
     * @Description: 价差重出结算处理逻辑
     * @Author: yangmingrui
     * @Date: 2025/3/12 13:13
     * @param: businessId 业务单据
     * @return: boolean
     */
    boolean handleSpreadResettlement(String businessId);

    /**
     * @MethodName: refreshSpreadLoanData
     * @Description: 刷新借贷项信息
     * @Author: yangmingrui
     * @Date: 2025/7/8 21:22
     * @param: businessId
     */
    void refreshSpreadLoanData(String businessId);

    /**
     * @MethodName: checkLoanData
     * @Description: 价差处理-检查借贷项数据
     * @Author: yangmingrui
     * @Date: 2025-7-10 13:18:54
     * @param: businessId
     * @return: String
     */
    String checkLoanData(String businessId);

    /**
     * @MethodName: reGenerateProcData
     * @Description: 重新生成价差业务数据
     * @Author: yangmingrui
     * @Date: 2025/8/3 21:06
     * @param: businessId
     */
    R reGenerateProcData(String businessId);

    /**
     * @Description 查询差异数据的价策数据
     * @param businessId 业务单号
     * @param procData 业务数据
     */
    void searchProcRppiData(String businessId, List<DiffFormSpreadProc> procData);

    /**
     * @Description 查询价策数据
     * @param businessId 业务单号
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.mdm.domain.MdmKmisPs>
     * @Author xinpu
     * @Date 2024-07-05 14:05
     */
    List<MdmKmisPs> searchSpreadPriceStratege(String businessId, SpreadPsFilterVo filter);

    /**
     * @Description 自动分配价策
     * @param businessId 业务单号
     * @Author xinpu
     * @Date 2026-03-03 11:09
     */
    void autoMatchPrice(String businessId);
}