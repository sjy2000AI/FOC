package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author liuliwen
 * @version 1.0
 * @description: 开票跟踪报表
 * @date 2024/8/20 8:43
 */
@Slf4j
@Service
public class AcrcBillReportService {

    private final RedisService redisService;
    private final HttpMuleService httpMuleService;

    public AcrcBillReportService(RedisService redisService, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 我司未开票明细表
     *
     * @param filter 过滤条件
     * @return
     */
    public AcrcInvcngOurcmpny getInvcngOurcmpny(AcrcInvcngOurcmpnyReq filter) {
        AcrcInvcngOurcmpny res = null;
        try {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(
                    CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_ACRC_BILL_INVCNG);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_DP);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.DP_UNINVOICED_FOLLOWUPS.getServiceName());
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
            //设置参数
            int pageNo = filter.getPageNo();
            int pageSize = filter.getPageSize();
            filter.setInvoiceStatus("未开票");
            Map<String, Object> params = BeanUtil.beanToMap(filter);
            //调用接口
            String resMsg = httpMuleService.doGet(
                    uri, params, headers, MuleServiceNameAcrcEnum.DP_UNINVOICED_FOLLOWUPS.getServiceDescription(), InterfaceType.DP_MDM);
            //解析返回结果
            if (StringUtils.isNotEmpty(resMsg)) {
//                log.info("我司未开票明细接口返回：{}", resMsg);
                res = JSONUtil.toBean(resMsg, AcrcInvcngOurcmpny.class);
                List<AcrcInvcngOurcmpnyItem> dataList = res.getData();
                if (CollectionUtil.isNotEmpty(dataList)) {
                    AtomicInteger startNo = new AtomicInteger((pageNo - 1) * pageSize + 1);
                    dataList.forEach(item -> {
                        item.setSerialNo(startNo.getAndIncrement());
                        // 拼接 zw送货地址：编码-描述
                        String addrCode = item.getRestrtnAddrCode();
                        String addrDesc = item.getRestrtnAddrDescrptn();
                        if (StringUtils.isNotEmpty(addrCode) || StringUtils.isNotEmpty(addrDesc)) {
                            String code = StringUtils.isNotEmpty(addrCode) ? addrCode : "";
                            String desc = StringUtils.isNotEmpty(addrDesc) ? addrDesc : "";
                            item.setZwDeliveryAddress(code + "-" + desc);
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("我司未开票明细接口异常：" + e.getMessage());
        }
        return res;
    }

    /**
     * 我司未开票明细表-对账批次汇总表
     *
     * @param filter 过滤条件
     * @return
     */
    public AcrcInvcngOurcmpnySum getInvcngOurcmpnySum(AcrcInvcngOurcmpnySumReq filter) {
        AcrcInvcngOurcmpnySum res = null;
        try {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(
                    CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_ACRC_BILL_INVCNG_SUM);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_DP);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.DP_UNINVOICED_FOLLOWUPS_SUM.getServiceName());
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
            //设置参数
            int pageNo = filter.getPageNo();
            int pageSize = filter.getPageSize();
            Map<String, Object> params = BeanUtil.beanToMap(filter);
            //调用接口
            String resMsg = httpMuleService.doGet(
                    uri, params, headers, MuleServiceNameAcrcEnum.DP_UNINVOICED_FOLLOWUPS_SUM.getServiceDescription(), InterfaceType.DP_MDM);
            //解析返回结果
            if (StringUtils.isNotEmpty(resMsg)) {
                log.info("我司未开票-对账批次汇总表接口返回：{}", resMsg);
                res = JSONUtil.toBean(resMsg, AcrcInvcngOurcmpnySum.class);
                List<AcrcInvcngOurcmpnySumItem> dataList = res.getData();
                if (CollectionUtil.isNotEmpty(dataList)) {
                    AtomicInteger startNo = new AtomicInteger((pageNo - 1) * pageSize + 1);
                    dataList.forEach(item -> {
                        item.setSerialNo(startNo.getAndIncrement());
                    });
                }
            }
            //返回结果

        } catch (Exception e) {
            log.error("我司未开票-对账批次汇总表接口异常：" + e.getMessage());
        }
        return res;
    }

    /**
     * 客户未对账明细
     *
     * @param filter 过滤条件
     * @return
     */
    public AcrcInvAcctrecnclCstmr getInvAcctrecnclCstmr(AcrcInvAcctrecnclCstmrReq filter) {
        AcrcInvAcctrecnclCstmr res = null;
        try {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(
                    CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_ACRC_BILL_ACCT_RECNCL);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_DP);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.DP_ACCT_RECNCL.getServiceName());
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
            //设置参数
            int pageNo = filter.getPageNo();
            int pageSize = filter.getPageSize();
            //固定参数
            //对账状态=‘0’
            filter.setAccountReconcileStatus("0");
            //欠款总额汇总<>0
            filter.setChargebackAmountSummary(BigDecimal.ZERO);
            //是否删除=‘N’
            filter.setDeleteFlag("N");
            Map<String, Object> params = BeanUtil.beanToMap(filter);
            //调用接口
            String resMsg = httpMuleService.doGet(
                    uri, params, headers, MuleServiceNameAcrcEnum.DP_ACCT_RECNCL.getServiceDescription(), InterfaceType.DP_MDM);
            //解析返回结果
            if (StringUtils.isNotEmpty(resMsg)) {
                log.info("客户未对账明细接口返回：{}", resMsg);
                res = JSONUtil.toBean(resMsg, AcrcInvAcctrecnclCstmr.class);
                List<AcrcInvAcctrecnclCstmrItem> dataList = res.getData();
                if (CollectionUtil.isNotEmpty(dataList)) {
                    AtomicInteger startNo = new AtomicInteger((pageNo - 1) * pageSize + 1);
                    dataList.forEach(item -> {
                        item.setSerialNo(startNo.getAndIncrement());
                    });
                }
            }
        } catch (Exception e) {
            log.error("客户未对账明细接口异常：" + e.getMessage());
        }
        return res;
    }

}
