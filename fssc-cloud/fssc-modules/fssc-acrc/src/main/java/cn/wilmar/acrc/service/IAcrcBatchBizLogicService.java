package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.dto.RuleResultMsg;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.BatchMatchParamVO;
import cn.wilmar.acrc.domain.vo.MergeAcctDataVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcBatchBizLogicService
 * @Description: 对账批次公共服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-12 14:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-12 14:53
 * @Comments: 对账批次公共服务类
 * @version: V1.0
 */
public interface IAcrcBatchBizLogicService {

    /**
     * @MethodName: genBatchBySpecifiedData
     * @Description: 根据指定数据生成对账批次
     * @Author: yangmingrui
     * @Date: 2024/3/5 11:17
     * @param: acrcRuleForm
     * @param: list
     * @return: boolean
     */
    ReturnMsg genBatchBySpecifiedData(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list);

    /**
     * @MethodName: genBatchBySpecifiedData
     * @Description: 根据指定数据生成对账批次
     * @Author: yangmingrui
     * @Date: 2024/3/5 11:17
     * @param: acrcRuleForm
     * @param: list
     * @return: boolean
     */
    ReturnMsg genBatchBySpecifiedData4Job(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list);

    ReturnMsg genBatchBySpecifiedData4JobForDirectInvoice(AcrcRuleForm acrcRuleForm, List<AcrcFormSapData> list);

    /**
     * @MethodName: joinSpecifiedBatch
     * @Description: 加入指定对账批次
     * @Author: yangmingrui
     * @Date: 2024/3/14 10:43
     * @param: ruleForm
     * @param: filter
     * @param: stList
     * @param: mktList
     * @return: boolean
     */
    ReturnMsg joinSpecifiedBatch(AcrcRuleForm ruleForm, BaseBatchVO filter, List<AcrcFormSettlementData> stList,
                                 List<AcrcFormDiscountFee> dfList, List<AcrcFormMarketData> mktList);

    /**
     * @MethodName: matchDataByBatchNo
     * @Description: 对特定对账批次匹配数据
     * @Author: yangmingrui
     * @Date: 2024/1/17 16:36
     * @param: batchNo 对账批次号
     * @param: msgList 消息列表
     * @param: fetchSapData 是否抓取SAP数据
     * @param: initiateSapList 新加入的sap数据
     * @param: fromJob 是否来自定时任务
     * @return: boolean
     */
    boolean matchDataByBatchNo(String batchNo, List<String> msgList, boolean fetchSapData,
                               List<AcrcFormSapData> initiateSapList, List<Integer> groupNoList, boolean fromJob) throws Exception;

    /**
     * @MethodName: matchByMrtl
     * @Description: 按物料匹配对账批次数据
     * @Author: yangmingrui
     * @Date: 2025/5/13 20:37
     * @param: batchNo
     * @param: msgList
     * @param: initiateSapList 新加入的sap数据
     * @param: fromJob 是否来自定时任务
     * @return: boolean
     */
    boolean matchByMrtl(String batchNo, boolean fetchSapData, List<String> msgList, List<AcrcFormSapData> initiateSapList, List<Integer> groupNoList, boolean fromJob) throws Exception;

    /**
     * @MethodName: triggerSubProcess
     * @Description: 对账批次触发子流程
     * @Author: yangmingrui
     * @Date: 2024/1/25 11:04
     * @param: head
     * @param: mtchMap
     * @param: mktList
     * @param: sapList
     * @param: msgList
     * @return: boolean
     */
    boolean triggerSubProcess(
            String batchNo, boolean fromMaster, List<String> msgList) throws Exception;

    /**
     * @MethodName: getExistTolerance
     * @Description: 获取对账批次中已匹配数据已有容差
     * @Author: yangmingrui
     * @Date: 2024/1/24 15:03
     * @param: batchNo
     * @param: toleranceType
     * @param: toleranceDimension
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     */
    Map<String, BigDecimal> getExistTolerance(String batchNo, String toleranceType, String toleranceDimension) throws Exception;

    /**
     * @MethodName: getDataToAcrc
     * @Description: 获取要对账的数据
     * @Author: yangmingrui
     * @Date: 2024/1/11 14:27
     * @param: salesOrg
     * @param: cust
     * @param: bu
     * @return: boolean
     */
    boolean getDataToAcrc(String salesOrg, String cust, String bu);

    /**
     * 通威直接开票
     *
     * @return boolean
     */
    boolean directInvoice();

    /**
     * @MethodName: compareAcrcCustData
     * @Description: 比对卖场数据
     * @Author: yangmingrui
     * @Date: 2024/1/12 14:06
     * @param: acrcRuleForm
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> compareAcrcCustData(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list) throws Exception;

    /**
     * @MethodName: cancelMatch
     * @Description: 对指定的匹配单号取消匹配
     * @Author: yangmingrui
     * @Date: 2024/1/17 13:26
     * @param: matchNoList
     * @return: boolean
     */
    boolean cancelMatch(List<String> matchNoList);

    /**
     * @MethodName: fetchInventoryData
     * @Description: 抓取借贷项及盘盈亏信息
     * @Author: yangmingrui
     * @Date: 2024/4/19 9:36
     * @param: batchNo
     * @param: head
     * @param: basisSapList
     */
    void fetchInventoryData(String batchNo, AcrcFormBatchHead head, List<AcrcFormSapData> basisSapList);

    /**
     * @MethodName: refreshSapData
     * @Description: 刷新SAP数据
     * @Author: yangmingrui
     * @Date: 2024/4/19 9:36
     * @param: batchNo
     * @return: boolean
     */
    boolean refreshSapData(String batchNo);

    /**
     * @MethodName: refreshInvoiceZdf
     * @Description: 刷新发票及ZDF信息
     * @Author: yangmingrui
     * @Date: 2024/5/1 21:03
     * @param: batchNo
     * @param: fromJob
     */
    void refreshInvoiceZdf(String batchNo, boolean fromJob) throws Exception;

    /**
     * @MethodName: autoMatch
     * @Description: 自动匹配方法
     * @Author: yangmingrui
     * @Date: 2024/5/24 14:55
     * @param: startDate
     */
    void autoMatch(Date startDate);

    /**
     * @MethodName: handleSapDataWriteOff
     * @Description: 处理我司数据反向冲销情况
     * @Author: yangmingrui
     * @Date: 2024/6/13 9:32
     * @param: batchNo
     * @param: groupNoMap
     */
    boolean handleSapDataWriteOff(String batchNo, Map<Integer, String> groupNoMap);

    /**
     * @MethodName: handleCustDataWriteOff
     * @Description: 处理客户数据反向冲销情况
     * @Author: yangmingrui
     * @Date: 2024/6/13 9:32
     * @param: batchNo
     * @param: groupNoMap
     */
    boolean handleCustDataWriteOff(String batchNo, Map<Integer, String> groupNoMap) throws Exception;

    /**
     * @MethodName: handleWriteOff
     * @Description: 对账数据更新或反向冲销处理逻辑
     * @Author: yangmingrui
     * @Date: 2024/6/19 10:50
     * @param: batchNo 对账批次号
     * @param: fromMaster 是否从主库查询
     * @param: fetchSapData 是否抓取最新的待对账我司数据
     * @param: needMatch 是否需要重新匹配
     * @param initiateSapList 新加入的SAP数据
     * @return: boolean
     */
    boolean handleWriteOff(String batchNo, boolean fromMaster, boolean fetchSapData, boolean needMatch, List<AcrcFormSapData> initiateSapList);

    /**
     * @MethodName: handleWriteOff4Job
     * @Description: 对账数据更新或反向冲销处理逻辑(Job使用)
     * @Author: yangmingrui
     * @Date: 2024/6/19 10:50
     * @param: batchNo 对账批次号
     * @param: fromMaster 是否从主库查询
     * @param: fetchSapData 是否抓取最新的待对账我司数据
     * @param: needMatch 是否需要重新匹配
     * @param initiateSapList 新加入的SAP数据
     * @return: boolean
     */
    boolean handleWriteOff4Job(String batchNo, boolean fromMaster, boolean fetchSapData, boolean needMatch, List<AcrcFormSapData> initiateSapList);

    /**
     * @MethodName: batchDataChanged
     * @Description: 对账批次数据是否发生变化
     * @Author: yangmingrui
     * @Date: 2024/10/28 11:01
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    boolean batchDataChanged(String batchNo);

    /**
     * @MethodName: withdrawMarkDeleData
     * @Description: 标记删除数据恢复
     * @Author: yangmingrui
     * @Date: 2024/11/12 21:20
     */
    void withdrawMarkDeleData() throws Exception;

    /**
     * @MethodName: batchMatch
     * @Description: 对账批次匹配逻辑处理
     * @Author: yangmingrui
     * @Date: 2025/1/9 15:06
     * @param: params
     * @return: boolean
     */
    boolean batchMatch(BatchMatchParamVO params);

    /**
     * @MethodName: invalidInProcessProc
     * @Description: 结束对账批次审批中的流程
     * @Author: yangmingrui
     * @Date: 2025/3/10 22:03
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    boolean invalidInProcessProc(String batchNo);

    /**
     * @MethodName: saveBatchFormWithMergeData
     * @Description: 和合并数据一起保存对账批次信息
     * @Author: yangmingrui
     * @Date: 2025/4/7 15:19
     * @param: batchForm 对账批次信息
     * @return: boolean
     */
    boolean saveBatchFormWithMergeData(AcrcBatchForm batchForm) throws Exception;

    /**
     * @MethodName: mergeAcct
     * @Description: 合并对账
     * @Author: yangmingrui
     * @Date: 2025/5/12 22:07
     * @param: mergeAcctDataVO
     * @return: RuleResultMsg
     */
    RuleResultMsg mergeAcct(MergeAcctDataVO mergeAcctDataVO) throws Exception;

    /**
     * @MethodName: handleAcctDataByBolUnit
     * @Description: 提单单位对账处理对账数据
     * @Author: yangmingrui
     * @Date: 2025/6/18 16:03
     * @param: saveData 是否保存数据
     * @param: onlyOneGrp 是否只有一个分组
     * @param: batchHead
     * @param: sapDataList
     * @param: marketDataList
     */
    void handleAcctDataByBolUnit(boolean saveData, boolean onlyOneGrp, AcrcFormBatchHead batchHead, List<AcrcFormSapData> sapDataList,
                                 List<AcrcFormMarketData> marketDataList);

    /**
     * @MethodName: handleSapDataAcctByBolUnit
     * @Description: 提单单位对账处理对账数据
     * @Author: yangmingrui
     * @Date: 2025/6/24 22:03
     * @param: saveData
     * @param: list
     */
    void handleSapDataAcctByBolUnit(boolean saveData, String firstSapMeins, List<AcrcFormSapData> list, List<AcrcFormMarketData> mktList);

}
