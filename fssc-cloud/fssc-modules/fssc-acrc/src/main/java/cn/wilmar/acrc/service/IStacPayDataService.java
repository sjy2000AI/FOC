package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.StacFormHkInvoice;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacPayDataForm;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.service
 * @description: 接收赊销清账回款发票、账扣信息
 * @author: guofeng5
 * @createAt: 2024-01-31 20:02
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-31 20:02
 * @comments: 接收赊销清账回款发票、账扣信息
 * @version: V1.0
 */
public interface IStacPayDataService {

    /**
     * 按销售组织，客户，加载回款发票数据，数据类型为I
     * @param: vkorg
     * @param: kunnr
     * @return:
     */
    List<StacFormPayDetail> queryHkInvoice(String vkorg, String kunnr);

    /**
     * 按销售组织，客户，加载回款账扣数据，数据类型为D
     * @param: vkorg
     * @param: kunnr
     * @return:
     */
    List<StacFormPayDetail> queryAcctDiscount(String vkorg, String kunnr);

    /**
     * 按id批量更新回款发票的发票号，发票金额
     * @param: list
     * @return:
     */
    int updateInvoiceBatch(List<StacFormHkInvoice> list);

    /**
     * 更新回款发票，回去账扣数据中SAP的可用状态
     * @param: payDetailList
     */
    void updateHkDataSapWrbtrvat(List<StacFormPayDetail> payDetailList);

    /**
     * 接收商联推送的回款发票、回款账扣数据
     * @param: payDataForm
     * @return:
     */
    EsbReturnMsg receivePayCustData(StacPayDataForm payDataForm) throws Exception;

    /**
     * @MethodName: syncCustData2Origin
     * @Description: 3.0客户收退货结算单数据需要同步至2.0
     * @Author: guof
     * @Date: 2024年4月7日16:06:23
     * @param: payDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    EsbReturnMsg syncPayCustData2Origin(StacPayDataForm payDataForm) throws Exception;

    /**
     * @MethodName: sendCustDataToFssc2
     * @Description: 回款信息推送2.0
     * @Author: yangmingrui
     * @Date: 2025/1/22 16:45
     * @param: payDataForm
     */
    void sendCustDataToFssc2(StacPayDataForm payDataForm);
}
