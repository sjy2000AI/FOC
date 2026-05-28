package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: CCP2服务
 * @Author: xinpu
 * @Date: 2024-08-13 18:17
 * @Version: v1.0
 **/
public interface ICcp2Service {

    /**
     * @Description 获取配置的url地址
     * @param key 系统配置key
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-08-14 8:29
     */
    String getSysConfigUrl(String key);

    /**
     * @Description get方式请求ccp2服务
     * @param url 请求地址
     * @param isAuth 是否需要认证
     * @param jsonBody 请求体
     * @return java.lang.String 响应内容
     * @Author xinpu
     * @Date 2024-08-13 18:19
     */
    String getCcp2Service(String url, boolean isAuth, String jsonBody);

    /**
     * @Description 获取CCP接口服务认证表头
     * @param
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @Author xinpu
     * @Date 2024-08-13 18:19
     */
    Map<String, String> getBasicAuthHeader();

    /**
     * @Description 同步CCP2中已开金税对账数据状态
     * @param salesOrg 销售组织
     * @param bu 事业部
     * @param customer 客户编码
     * @param fromDate 开始日期
     * @param toDate 结束日期
     * @return boolean
     * @Author xinpu
     * @Date 2024-08-14 8:25
     */
    int synchCcp2InvoicedMarketData(String salesOrg, String bu, String customer, Date fromDate, Date toDate);

    /**
     * @MethodName: synchCcp2InvoicedSapData
     * @Description: 同步CCP2我司数据中已开金税对账数据状态
     * @Author: yangmingrui
     * @Date: 2024/12/3 22:24
     * @param: salesOrg 销售组织
     * @param: bu 事业部
     * @param: customer 客户
     * @param: fromDate 开始日期
     * @param: toDate 结束日期
     * @return: int 同步到的数量
     */
    int synchCcp2InvoicedSapData(String salesOrg, String bu, String customer, Date fromDate, Date toDate);
}