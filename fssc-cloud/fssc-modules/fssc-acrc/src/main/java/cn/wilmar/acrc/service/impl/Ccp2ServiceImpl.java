package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.config.properties.Fssc2Properties;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.service.IAcrcFormDiscountFeeService;
import cn.wilmar.acrc.service.IAcrcFormSettlementDataService;
import cn.wilmar.acrc.service.ICcp2Service;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteMdmSapDelvoService;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.domain.AcrcRecordDelvo;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Base64Utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @Description: CCP2服务实现类
 * @Author: xinpu
 * @Date: 2024-08-13 18:20
 * @Version: v1.0
 **/
@Service
@Slf4j
public class Ccp2ServiceImpl implements ICcp2Service {
    private final RedisService redisService;
    private final IAcrcFormSettlementDataService settlementDataService;
    private final IAcrcFormDiscountFeeService discountFeeService;
    private final RemoteMdmSapInvoiceService remoteMdmSapInvoiceService;
    private final RemoteMdmSapDelvoService remoteMdmSapDelvoService;
    private final Fssc2Properties fssc2Properties;

    @Autowired
    public Ccp2ServiceImpl(RedisService redisService,
                           IAcrcFormSettlementDataService settlementDataService,
                           IAcrcFormDiscountFeeService discountFeeService,
                           RemoteMdmSapInvoiceService remoteMdmSapInvoiceService,
                           RemoteMdmSapDelvoService remoteMdmSapDelvoService,
                           Fssc2Properties fssc2Properties) {
        this.redisService = redisService;
        this.settlementDataService = settlementDataService;
        this.discountFeeService = discountFeeService;
        this.remoteMdmSapInvoiceService = remoteMdmSapInvoiceService;
        this.remoteMdmSapDelvoService = remoteMdmSapDelvoService;
        this.fssc2Properties = fssc2Properties;
    }

    @Override
    public String getSysConfigUrl(String key) {
        return redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + key);
    }

    @Override
    public String getCcp2Service(String url, boolean isAuth, String jsonBody) {
        Map<String, String> header = new HashMap<>();
        if (isAuth) {
            header = getBasicAuthHeader();
        }
        return HttpRequest.get(url)
                .addHeaders(header)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(jsonBody)
                .execute()
                .body();
    }

    @Override
    public Map<String, String> getBasicAuthHeader() {
        String username = fssc2Properties.getBasicAuth().getUsername();
        String password = fssc2Properties.getBasicAuth().getPassword();
        String credentials = username + ":" + password;
        String encodedCredentials = Base64Utils.encodeToString(credentials.getBytes());
        Map<String, String> header = new HashMap<>();
        // 设置头部信息
        header.put("Authorization", "Basic " + encodedCredentials);

        return header;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int synchCcp2InvoicedMarketData(String salesOrg, String bu, String customer, Date fromDate, Date toDate) {
        String url = getSysConfigUrl(DictConstant.CCP2_SYNC_INVOICED_MARKET_DATA);
        if (StringUtils.isEmpty(url)) {
            log.error("获取同步CCP2已开金税卖场数据uuid接口配置地址失败");
            throw new ServiceException("获取同步CCP2已开金税卖场数据uuid接口配置地址失败");
        }
        String strFromData;
        String strToData;
        if (fromDate == null || toDate == null) {
            // 日期为空是，默认取当前日期和前2个月的1号
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtils.YYYY_MM_DD);
            // 获取当前日期
            LocalDate today = LocalDate.now();
            // 获取两个月前的第一天
            LocalDate firstDayOfTwoMonthsAgo = today.with(TemporalAdjusters.firstDayOfMonth()).minusMonths(2);
            strFromData = formatter.format(firstDayOfTwoMonthsAgo);
            strToData = formatter.format(today);
        } else {
            strFromData = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, fromDate);
            strToData = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, toDate);
        }
        // 拼接参数
        url = url + "?vkorg=" + salesOrg + "&bu=" + bu + "&kunnr=" + customer + "&fromDate=" + strFromData + "&toDate=" + strToData;
        String body = getCcp2Service(url, true, null);
        log.info("CCP2已开金税卖场数据uuid接口：{},返回数据：{}", url, body);
        if (StringUtils.isEmpty(body)) {
            throw new ServiceException("查询可同步的CCP2已开金税卖场数据接口，返回空！");
        }
        // 转换数据
        List<String> handleUuidList = JSONUtil.toList(body, String.class);
        if (CollUtil.isNotEmpty(handleUuidList)) {
            // 同步数据
            List<List<String>> partition = ListUtil.partition(handleUuidList, 1000);
            settlementDataService.update(new LambdaUpdateWrapper<AcrcFormSettlementData>()
                    .set(AcrcFormSettlementData::getIsAcct, AcrcConstant.COMM_YES_NUMBER)
                    .and(o -> partition.forEach(subList -> o.or().in(AcrcFormSettlementData::getUuid, subList))));
            discountFeeService.update(new LambdaUpdateWrapper<AcrcFormDiscountFee>()
                    .set(AcrcFormDiscountFee::getIsAcct, AcrcConstant.COMM_YES_NUMBER)
                    .and(o -> partition.forEach(subList -> o.or().in(AcrcFormDiscountFee::getUuid, subList))));

        }
        return handleUuidList.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int synchCcp2InvoicedSapData(String salesOrg, String bu, String customer, Date fromDate, Date toDate) {
        String url = getSysConfigUrl(DictConstant.CCP2_SYNC_INVOICED_SAP_DATA);
        if (StringUtils.isEmpty(url)) {
            log.error("获取同步CCP2已开金税我司数据uuid接口配置地址失败");
            throw new ServiceException("获取同步CCP2已开金税我司数据uuid接口配置地址失败");
        }
        String strFromData;
        String strToData;
        if (fromDate == null || toDate == null) {
            // 日期为空是，默认取当前日期和前2个月的1号
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtils.YYYY_MM_DD);
            // 获取当前日期
            LocalDate today = LocalDate.now();
            // 获取两个月前的第一天
            LocalDate firstDayOfTwoMonthsAgo = today.with(TemporalAdjusters.firstDayOfMonth()).minusMonths(2);
            strFromData = formatter.format(firstDayOfTwoMonthsAgo);
            strToData = formatter.format(today);
        } else {
            strFromData = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, fromDate);
            strToData = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, toDate);
        }
        // 拼接参数
        url = url + "?vkorg=" + salesOrg + "&bu=" + bu + "&kunnr=" + customer + "&fromDate=" + strFromData + "&toDate=" + strToData;
        String body = getCcp2Service(url, true, null);
        log.info("CCP2已开金税我司数据uuid接口：{},返回数据：{}", url, body);
        if (StringUtils.isEmpty(body)) {
            throw new ServiceException("查询可同步的CCP2已开金税我司数据接口，返回空！");
        }
        // 转换数据
        List<String> rsList = JSONUtil.toList(body, String.class);
        if (CollUtil.isNotEmpty(rsList)) {
            List<List<String>> partList = ListUtil.partition(rsList, 1000);
            for(List<String> subList : partList){
                List<MdmSapInvoiceItem> filterList = convertToInvoiceItemList(subList);
                List<MdmSapInvoiceItem> invoiceList = Optional.ofNullable(
                        remoteMdmSapInvoiceService.batchQueryInvoiceItem(filterList, SecurityConstants.INNER))
                        .map(R::getData).orElseGet(Collections::emptyList);
                if(CollUtil.isNotEmpty(invoiceList)){
                    List<AcrcRecordDelvo> recordList = convertAcctRecord(invoiceList);
                    remoteMdmSapDelvoService.saveRecord(recordList, SecurityConstants.INNER);
                }
            }

        }
        return rsList.size();
    }

    private List<MdmSapInvoiceItem> convertToInvoiceItemList(List<String> list) {
        return list.stream()
                .map(str -> str.split("&"))
                .map(parts -> {
                    MdmSapInvoiceItem bean = new MdmSapInvoiceItem();
                    bean.setInvoice(parts[0]);
                    bean.setPosnr(parts[1]);
                    return bean;
                }).toList();
    }

    private List<AcrcRecordDelvo> convertAcctRecord(List<MdmSapInvoiceItem> list){
        return list.stream()
                .map(item -> {
                    AcrcRecordDelvo record = new AcrcRecordDelvo();
                    record.setVbeln(item.getVgbel());
                    record.setPosnr(item.getVgpos());
                    record.setBatchNo("CCP2");
                    return record;
                }).toList();
    }
}