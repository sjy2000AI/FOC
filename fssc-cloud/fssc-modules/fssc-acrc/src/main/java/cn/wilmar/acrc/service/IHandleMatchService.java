package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import cn.wilmar.acrc.domain.dto.MatchDataResultDto;
import cn.wilmar.acrc.domain.vo.*;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;

import java.util.List;
import java.util.Map;

/**
 * @Description: 处理无法匹配流程服务类
 * @Author: xinpu
 * @Date: 2024-01-16 17:32
 * @Version: v1.0
 **/
public interface IHandleMatchService {
    /**
     * @Description 创建表单
     * @param data 入参
     * @return boolean
     * @Author xinpu
     * @Date 2024-01-31 8:46
     */
    boolean createForm(MatchVo data) throws Exception;

    /**
     * @Description 根据业务单号删除价差数据
     * @param businessId 业务单号
     * @Author xinpu
     * @Date 2024-03-02 14:20
     */
    boolean deleteByBusinessId(String businessId);

    /**
     * @Description 取消匹配数据
     * @param data 匹配数据，包含业务单号，待取消匹配的分组号
     * @return boolean
     * @Author xinpu
     * @Date 2024-01-16 22:59
     */
    boolean cancelMatch(CancelMatchVo data);

    /**
     * @Description 根据业务单号查询批次号
     * @param businessId 业务单号
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-04-22 21:43
     */
    String getBatchNoByBusinessId(String businessId);

    /**
     * @Description 根据业务单号和分组号查询匹配数据
     * @param batchNo 业务单号
     * @param balanceCompareNumberType 对账比较数量类型
     * @param handleMrtlList 待查询物料清单
     * @param tempMrtlMap 物料的临时物料关系
     * @param tabType   标签类型，行项目数据类型
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.diff.domain.dto.DiffFormMatchDisDto>
     * @Author xinpu
     * @Date 2024-03-25 15:57
     */
    List<DiffFormMatchDisDto> searchItemData(String batchNo, String balanceCompareNumberType,
                                             List<String> handleMrtlList,
                                             Map<String, String> tempMrtlMap,
                                             String tabType,
                                             Map<String, MultiVauleFilterVo> filter);

    /**
     * @Description 检查扩展物料映射
     * @param data 待处理数据
     * @return cn.wilmar.diff.domain.dto.MatchDataResultDto
     * @Author xinpu
     * @Date 2024-03-25 15:57
     */
    MatchDataResultDto checkExpandMrtlMap(List<DiffFormMatchDisDto> data);

    /**
     * @Description 处理未匹配数据
     * @param data 待处理数据
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @Author xinpu
     * @Date 2024-03-25 18:14
     */
    R<MatchDataResultDto> handleUnMatchData(String businessId, HandleMatchVo data);

    /**
     * @Description 处理未匹配数据：拆分或盘盈亏
     * @param data 待处理数据
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @Author xinpu
     * @Date 2024-03-25 18:14
     */
    R subsequentHandle(String businessId, SubsequentHandleVo data);

    /**
     * @Description 恢复卖场对账数据待对账状态
     * @param data 待处理卖场单边数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-04-23 9:17
     */
    MatchDataResultDto recoverMarketData(List<DiffFormMatchDisDto> data);

    /**
     * @Description 保存备注内容
     * @param data 待处理数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-25 18:52
     */
    boolean updateCommentsByGroupNo(List<DiffFormMatchDisDto> data);

    /**
     * @Description 合并无法匹配数据和我方单边数据
     * @param acrcFormBatchHead 对账批次表头
     * @param input 无法匹配数据
     * @param handleMrtlList  卖场待查询的物料清单
     * @param handleMrtlMap  临时当前批次所有物料映射关系
     * @param filter 过滤条件
     * @Author xinpu
     * @Date 2024-03-28 15:27
     */
    void mergeSapUnilateralData(AcrcFormBatchHead acrcFormBatchHead,
                                List<DiffFormMatchDisDto> input,
                                List<String> handleMrtlList,
                                Map<String, String> handleMrtlMap,
                                Map<String, MultiVauleFilterVo> filter);
    /**
     * @Description 查询我司待对账数据-导出时用
     * @param acrcFormBatchHead 对账批次表头
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     * @Author xinpu
     * @Date 2024-12-23 10:55
     */
    List<AcrcFormSapData> searchSapUnilateralDataForExport(AcrcFormBatchHead acrcFormBatchHead);

    /**
     * @Description 处理我司待对账数据-导出时用
     * @param acrcFormBatchHead 对账批次表头
     * @param handleSapData 我司待对账数据
     * @param input 待处理数据
     * @param handleMrtlList 待处理物料清单
     * @param tempMrtlMap 物料映射数据
     * @param isSearchPurelySapUnilateral 是否处理物料匹配不上的我司单边数据
     * @Author xinpu
     * @Date 2024-12-23 10:56
     */
    void mergeSapUnilateralDataForExport(AcrcFormBatchHead acrcFormBatchHead,
                                         List<AcrcFormSapData> handleSapData,
                                         List<DiffFormMatchDisDto> input,
                                         List<String> handleMrtlList,
                                         Map<String, String> tempMrtlMap,
                                         boolean isSearchPurelySapUnilateral);

    /**
     * @Description 根据业务单号查询对账批次表头数据
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.api.domain.AcrcFormBatchHead
     * @Author xinpu
     * @Date 2024-04-25 20:23
     */
    AcrcFormBatchHead searchBatchHead(String businessId);

    /**
     * @Description 查询卖场物料清单
     * @param batchHead 对账批次号表头
     * @param tabType 标签类型
     * @param filter 过滤条件
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-04-28 1:47
     */
    List<AcrcFormMarketData> searchMarketAllMrtl(AcrcFormBatchHead batchHead, String balanceCompareNumberType, String tabType, Map<String, MultiVauleFilterVo> filter);

    /**
     * @Description 无过滤条件分页查询卖场物料
     * @param batchHead 对账批次号表头
     * @param tabType 标签类型
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     * @Author xinpu
     * @Date 2024-12-16 8:53
     */
    List<String> searchMarketMrtlByPage(AcrcFormBatchHead batchHead, String tabType);

    /**
     * @Description 根据对账批次号刷新匹配
     * @param businessId 业务单号
     * @param msgList 消息list
     * @return boolean
     * @Author xinpu
     * @Date 2024-04-26 9:11
     */
    boolean matchDataByBatchNo(String businessId, List<String> msgList, List<DiffFormMatchDisDto> sapSingleData, List<DiffFormMatchDisDto> handledData);


    /**
     * @Description 批量触发盘盈亏
     * @param businessId
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @Author xinpu
     * @Date 2024-04-28 18:46
     */
    R handleBatchInventory(java.lang.String businessId);

    /**
     * @Description 查询未理货提单号清单：无系统发票的提单号
     * @param batchNo 对账批次号
     * @param balanceCompareNumberType 对账比较数量类型
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     * @Author xinpu
     * @Date 2024-04-29 0:34
     */
    List<AcrcFormSapData> searchNoTallyData(String batchNo, String balanceCompareNumberType, Map<String, MultiVauleFilterVo> filter);

    /**
     * @Description 查询已取消标签页数据
     * @param batchNo 对账批次号
     * @param balanceCompareNumberType 对账比较数量类型
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     * @Author xinpu
     * @Date 2024-10-15 14:04
     */
    List<AcrcFormMarketDataDele> searchCancelData(String batchNo, String balanceCompareNumberType, Map<String, MultiVauleFilterVo> filter);

    /**
     * @Description 盘盈亏流程查询可关联数据
     * @param batchNo 对账批次号
     * @param isBox 是否箱
     * @param inventoryGroupNoList 草稿和在途的系统发起盘盈亏分组号清单
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     * @Author xinpu
     * @Date 2024-04-30 8:53
     */
    List<AcrcFormSapData> getMatchDataForInventory(String batchNo, boolean isBox, List<Integer> inventoryGroupNoList);

    /**
     * @Description 根据查询条件查询我司单边数据
     * @param data 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     * @Author xinpu
     * @Date 2024-04-30 13:50
     */
    List<DiffFormMatchDisDto> searchSapUnilateralData(SapUnilateralDataVo data);

    /**
     * @Description 查询系统发起盘盈亏数据未回写对账平台分组号分组号清单
     * @param batchNo 对账批次号
     * @return java.util.List<java.lang.Integer>
     * @Author xinpu
     * @Date 2024-05-05 19:15
     */
    List<Integer> searchInventoryGroupNo(String batchNo);

    /**
     * @Description 刷新对账平台理货状态
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-05-05 19:15
     */
    R refreshTallyStatus(String businessId);

    /**
     * @Description 结束流程前校验
     * @param businessId
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-05-09 14:18
     */
    R verifyEndProc(String businessId);

    /**
     * @Description 处理未理货数据的对账岗
     * @param batchNo 对账批次号
     * @param output 未理货数据
     * @Author xinpu
     * @Date 2024-10-15 14:34
     */
    void handleTallyEmpname(String batchNo, List<DiffFormMatchDisDto> output);

    /**
     * @Description 根据单据号查询待处理数据数量
     * @param businessId 业务单号
     * @return java.util.Map<java.lang.String,java.lang.Integer>
     * @Author xinpu
     * @Date 2025-01-16 15:36
     */
    Map<String, Integer> getMatchCount(String businessId);

    /**
     * @MethodName: deleteGroupSapData
     * @Description: 删除分组内我司数据
     * @Author: yangmingrui
     * @Date: 2025/7/16 13:58
     * @param: businessId
     * @param: data
     */
    void deleteGroupSapData(String businessId, HandleMatchVo data);

    /**
     * @MethodName: queryCustMergeDetail
     * @Description: 查询客户合并明细数据
     * @Author: yangmingrui
     * @Date: 2025/7/29 22:58
     * @param: data
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     */
    List<DiffFormMatchDisDto> queryCustMergeDetail(String businessId, DiffFormMatchDisDto data);

    /**
     * @MethodName: deleteBatchSapData
     * @Description: 删除批次内我司数据
     * @Author: yangmingrui
     * @Date: 2025/10/27 15:47
     * @param: businessId
     * @param: data
     * @return: cn.wilmar.acrc.domain.dto.MatchDataResultDto
     */
    MatchDataResultDto deleteBatchSapData(String businessId, String nodeId, HandleMatchVo data);

    /**
     * @Description 处理单边数据匹配
     * @param businessId 业务单号
     * @param data 待处理数据
     * @return cn.wilmar.acrc.domain.dto.MatchDataResultDto
     * @Author xinpu
     * @Date 2026-02-03 15:14
     */
    MatchDataResultDto handleSingleSideMatch(String businessId, HandleSingleSideMatchVo data);

    /**
     * @Description 确认单边数据匹配
     * @param businessId 业务单号
     * @param data 待处理数据
     * @Author xinpu
     * @Date 2026-02-26 9:14
     */
    void confirmSingleSideMatch(String businessId, HandleSingleSideMatchVo data);
}
