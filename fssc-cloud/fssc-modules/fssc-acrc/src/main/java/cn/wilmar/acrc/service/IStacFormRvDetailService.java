package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.AcrcStacForm;
import cn.wilmar.acrc.domain.dto.StacRvMergeFilter;
import cn.wilmar.acrc.domain.rfc.StacItemForceEnd;
import cn.wilmar.acrc.domain.rfc.StacItemOperateC;
import cn.wilmar.acrc.domain.rfc.StacItemOperateP;
import cn.wilmar.acrc.domain.rfc.StacReceiveRv;
import cn.wilmar.acrc.domain.vo.RvUsedDetailVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【stac_form_rv_detail(单据中rv单信息)】的数据库操作Service
 * @createDate 2024-02-02 11:13:55
 */
public interface IStacFormRvDetailService extends IService<StacFormRvDetail> {

    /**
     * 按业务单号获取RV单信息
     * @param: businessId
     * @return:
     */
    List<StacFormRvDetail> queryStacRvDataById(String businessId);

    /**
     * 获取当前RV单最大行号
     * @param: businessId
     * @return:
     */
    int queryRvDetailMaxRvId(String businessId);



    /**
     * 通过RV单获取智能对账系统配置单号
     * @param: rvDetailList
     * @return:
     */
    Map<String, AcrcFormRuleBasis> queryRuleBusId(List<StacFormRvDetail> rvDetailList);

    /**
     * 统计需要记账，清账的RV单金额
     * @param: list
     * @return:
     */
    BigDecimal getRvTotalAmount(List<StacFormRvDetail> list);

    /**
     * 设置RV单调用SAP服务时传送的行号
     * @param: list
     * @param: stacBusinessId
     */
    void setToEccInfo(List<StacFormRvDetail> list, String stacBusinessId);

    /**
     * 通过RV单数据关联应收明细的关联单号获取此银行流水所有的RV单信息
     * @param: stacBusinessId
     * @return:
     */
    List<StacFormRvDetail> queryRvDetailByStacBusinessId(String stacBusinessId);

    /**
     * 返回需要查询款项合并的银行流水号
     * @param: filter
     * @return:
     */
    List<String> queryMergeBankrefid(StacRvMergeFilter filter);

    /**
     * 查询需要款项合并信息
     * @param: filter
     * @param: bankrefid
     * @return:
     */
    List<StacFormRvDetail> queryRvMergeData(StacRvMergeFilter filter, List<String> bankrefid);

    /**
     * 排除在途单据
     * @param: businessId
     * @param: rvDetails
     * @return:
     */
    List<StacFormRvDetail> setInProcInfo(String businessId, List<StacFormRvDetail> rvDetails, boolean excludeInProc);

    /**
     * 检查是否包含在途单据
     * @param: businessId
     * @param: rvDetails
     * @return:
     */
    List<StacFormRvDetail> queryInProcInfo(String businessId,List<StacFormRvDetail> rvDetails);

    /**
     * 更新赊销客户应收清账申请子流程中rv单信息中原rv单id
     * @param: rvDetailList
     * @return:
     */
    void updateRvRriginalId(List<StacFormRvDetail> rvDetailList);

    /**
     * 按主流程业务单号，rv单凭证号，凭证行项目号，记账年份更新子流程信息
     * @param: rvDetailList
     * @return:
     */
    void updateSubProcBusid(List<StacFormRvDetail> rvDetailList);

    /**
     * 按id更新RV单备注字段数据信息
     * @param: rvDetailList
     * @return:
     */
    int updateRvDetailRemarks(List<StacFormRvDetail> rvDetailList);

    /**
     * 用银行流水号判断是否能够触发清账流水
     * @param: bankrefid
     * @param: wrbtrRv
     * @param: lastBusId
     * @return:
     */
    boolean checkTriggerProc(String bankrefid, StacReceiveRv receiveRv, String lastBusId);

    /**
     * 按银行流水号获取最后一个业务单号
     * @param: bankrefid
     * @return:
     */
    String queryLastBusId(String bankrefid);

    /**
     * 按公司代码+凭证号+记账日期的年份生成行项目的key
     * @param: bukrs
     * @param: belnr
     * @param: jzdatYear
     * @return:
     */
    String queryRvItemKey(String bukrs, String belnr, String jzdatYear);

    /**
     * 将应收明细转换成记账操作结构数据
     * @param: processId
     * @param: budat
     * @param: payDetails
     * @return: 返回mule接口结构的记账操作结构
     */
    List<StacItemOperateP> convertRvItemDataP(String processId, Date budat, List<StacFormRvDetail> rvDetails);

    /**
     * 将应收明细转换成记账操作结构数据
     * @param: processId
     * @param: budat
     * @param: payDetails
     * @return: 返回mule接口结构的记账操作结构
     */
    List<StacItemOperateC> convertRvItemDataC(String processId, Date budat, List<StacFormRvDetail> rvDetails);

    /**
     * 将应收明细转换成强制结束操作结构数据
     * @param: payDetails
     * @return: 返回mule接口结构的强制结束操作结构
     */
    List<StacItemForceEnd> convertRvItemDataForceEnd(String processId, List<StacFormRvDetail> rvDetails);

    /**
     * 按业务单号，rv单号，批量更新凭证行项目号
     * @param: list
     * @return:
     */
    void batchUpdateBelnr(List<StacFormRvDetail> list);

    /**
     * 验证RV单数据是否符合做清账的规则
     * @param: list
     * @return:
     */
    List<String> checkRvDetail(List<StacFormRvDetail> list);

    /**
     * 按业务单号查询关联应收明细单号
     * @param: busIdList
     * @return:
     */
    List<String> queryStacRefId(List<String> busIdList);

    /**
     * 从数据库获取凭证行项目号，更新至RV单行项目中
     * @param: stacForm
     */
    void setRvDetailBuzei(AcrcStacForm stacForm);

    /**
     * @MethodName: queryRvDetailFromMaster
     * @Description: 从主库查询rv单信息
     * @Author: yangmingrui
     * @Date: 2025/3/27 21:42
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormRvDetail>
     */
    List<StacFormRvDetail> queryRvDetailFromMaster(String businessId);

    /**
     * @MethodName: queryUnMtchRvList
     * @Description: 查询所有未匹配未清明细的RV单信息
     * @Author: yangmingrui
     * @Date: 2025/5/16 15:57
     * @param: rvList
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormRvDetail>
     */
    List<StacFormRvDetail> queryUnMtchRvList(List<StacFormRvDetail> rvList);

    /**
     * @MethodName: queryRvUsedDetail
     * @Description: 查询RV单已使用情况
     * @Author: yangmingrui
     * @Date: 2025/8/9 11:57
     * @param: xblnrList
     * @return: java.util.Map<java.lang.String, cn.wilmar.acrc.domain.vo.RvUsedDetailVO>
     *
     */
    Map<String, RvUsedDetailVO> queryRvUsedDetail(List<String> xblnrList);
}
