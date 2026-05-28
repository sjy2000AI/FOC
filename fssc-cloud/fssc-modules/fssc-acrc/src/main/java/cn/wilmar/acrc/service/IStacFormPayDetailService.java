package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.rfc.StacItemForceEnd;
import cn.wilmar.acrc.domain.rfc.StacItemOperateC;
import cn.wilmar.acrc.domain.rfc.StacItemOperateP;
import cn.wilmar.acrc.domain.rfc.StacItemOperateR;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【stac_form_pay_detail(单据的付款明细信息)】的数据库操作Service
 * @createDate 2024-02-01 16:47:58
 */
public interface IStacFormPayDetailService extends IService<StacFormPayDetail> {

    /**
     * 按业务单号获取付款明细信息
     * @param: businessId
     * @return:
     */
    List<StacFormPayDetail> queryStacPayDataById(String businessId);

    /**
     * 更新记账、清账、冲销凭证信息
     * @param: payDetailList
     * @return:
     */
    int updateBatchVoucher(List<StacFormPayDetail> payDetailList);

    /**
     * 统计需要记账，清账的应该明细数据金额
     * @param: payDetailList
     * @return:
     */
    BigDecimal getPayTotalAmount(List<StacFormPayDetail> payDetailList);

    /**
     * 查询结果更新在途单据信息
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @param: businessId
     * @param: payDetails
     * @return:
     */
    List<StacFormPayDetail> setInProcInfo(String vkorg, String kunnr, String kkber, List<String> stacRefIdList, List<StacFormPayDetail> payDetails);

    /**
     * 查询应收明细在途单据
     * @param: businessId
     * @param: payDetails
     * @return:
     */
    List<StacFormPayDetail> queryInProcInfo(String vkorg, String kunnr, String kkber, List<String> stacRefIdList, List<StacFormPayDetail> payDetails);
    /**
     * 将应收明细转换成记账操作结构数据
     * @param: payDetails
     * @return: 返回mule接口结构的记账操作结构
     */
    List<StacItemOperateP> convertPayItemDataP(String processId, String waers, Date budat, List<StacFormPayDetail> payDetails);

    /**
     * 将应收明细转换成清账操作结构数据
     * @param: payDetails
     * @return: 返回mule接口结构的清账操作结构
     */
    List<StacItemOperateC> convertPayItemDataC(String processId, Date budat, List<StacFormPayDetail> payDetails);

    /**
     * 将应收明细转换成冲销操作结构数据
     * @param: payDetails
     * @return: 返回mule接口结构的冲销操作结构
     */
    List<StacItemOperateR> convertPayItemDataR(String processId, List<StacFormPayDetail> payDetails);

    /**
     * 将应收明细转换成强制结束操作结构数据
     * @param: payDetails
     * @return: 返回mule接口结构的强制结束操作结构
     */
    List<StacItemForceEnd> convertPayItemDataForceEnd(String processId, List<StacFormPayDetail> payDetails);

    /**
     * 生成应收明细行项目唯一标识
     * @param: payDetail
     * @return:
     */
    String queryPayItemKey(StacFormPayDetail payDetail);

    /**
     * 验证应收明细数据是否符合做清账的规则
     * @param: payDetailList
     * @return:
     */
    List<String> checkPayDetail(String vkorg, String kunnr, String kkber, String businessId, List<StacFormPayDetail> payDetailList);

    /**
     * 按RV单的关联单号查询应收明细
     * @param: stacRefIdList
     * @return:
     */
    List<StacFormPayDetail> queryPayDetailByStacRefId(List<String> stacRefIdList);

    /**
     * @MethodName: queryEmailPayDetail
     * @Description: 查询邮件发送付款明细
     * @Author: yangmingrui
     * @Date: 2024/11/18 22:12
     * @param: vkorg
     * @param: bu
     * @param: kunnr
     * @return: java.util.List<cn.wilmar.acrc.domain.StacEmailPayDetail>
     */
    List<StacEmailPayDetail> queryEmailPayDetail(String vkorg, String bu, String kunnr);

    /**
     * @MethodName: queryPayDetailFromMaster
     * @Description: 从主库查询付款明细
     * @Author: yangmingrui
     * @Date: 2025/3/27 21:45
     * @param: stacRefIdList
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormPayDetail>
     */
    List<StacFormPayDetail> queryPayDetailFromMaster(List<String> stacRefIdList);
}
