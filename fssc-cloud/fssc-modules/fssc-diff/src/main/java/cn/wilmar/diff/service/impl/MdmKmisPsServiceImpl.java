package cn.wilmar.diff.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcNotifyAcctConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import cn.wilmar.diff.constant.DictConstant;
import cn.wilmar.diff.constant.KmisConstant;
import cn.wilmar.diff.domain.vo.KmisPriceStrategyItemVo;
import cn.wilmar.diff.domain.vo.KmisPriceStrategyVo;
import cn.wilmar.diff.mapper.MdmKmisPsMapper;
import cn.wilmar.diff.rabbitmq.PriceStrategyProducer;
import cn.wilmar.diff.service.IMdmKmisPsService;
import cn.wilmar.diff.util.Ccp2Util;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParsePosition;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.*;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_ps(kmis直连价策单主数据)】的数据库操作Service实现
 * @createDate 2024-03-08 15:14:02
 */
@Slf4j
@Service
public class MdmKmisPsServiceImpl extends ServiceImpl<MdmKmisPsMapper, MdmKmisPs>
        implements IMdmKmisPsService {
    private final MdmKmisPsMapper psMapper;
    private final RedisService redisService;
    private final HttpMuleService httpMuleService;
    private final PriceStrategyProducer priceStrategyProducer;
    private final DateTimeFormatter kmisFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSSS");

    @Autowired
    public MdmKmisPsServiceImpl(MdmKmisPsMapper psMapper,
                                RedisService redisService,
                                HttpMuleService httpMuleService,
                                PriceStrategyProducer priceStrategyProducer) {
        this.psMapper = psMapper;
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
        this.priceStrategyProducer = priceStrategyProducer;
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void saveAndUpdatePsData(KmisPriceStrategyVo data, String transId) {
        // JSONUtil.toJsonStr() 方法默认不会包含值为 null 的属性，在此设置false，时间格式：yyyy-MM-dd HH:mm:ss
        JSONConfig jsonConfig = new JSONConfig().setDateFormat(DatePattern.NORM_DATETIME_PATTERN);
        jsonConfig.setIgnoreNullValue(false);
        // 6492 中台价策对接 20251212 中台必传：MDP，kmis为空
        String batch = data.getBatch();
        boolean isMdp = StringUtils.equals(KmisConstant.DATA_SOURCE_MDP, data.getDataSource());
        // 数据校验
        List<KmisPriceStrategyItemVo> priceList = data.getPricing();
        // 声明：回写KMIS消息-JSON格式
        JSONObject toKims = new JSONObject();
        // 声明：回写KMIS消息-表头集合
        JSONArray aHeaders = new JSONArray();
        if (CollUtil.isEmpty(priceList)) {
            aHeaders.add(getHeaderJsonObject(batch, KmisConstant.MESSAGE_CODE_ERROR, "价策数据为空"));
        } else {
            // 原始数据个数
            int size = priceList.size();
            for (int i = size - 1; i > -1; i--) {
                KmisPriceStrategyItemVo psBean = priceList.get(i);
                // 检查必填项
                String errorMsg = this.checkPsData(psBean, isMdp);
                if (StringUtils.isNotEmpty(this.checkPsData(psBean, isMdp))) {
                    priceList.remove(i);
                    aHeaders.add(0, getHeaderJsonObject(psBean.getApplyNo(), KmisConstant.MESSAGE_CODE_ERROR, errorMsg));
                }
            }

            if (CollUtil.isNotEmpty(priceList)) {
                try {
                    // 转换价差数据
                    List<MdmKmisPs> mdmKmisPsList = this.convertPsData(data);
                    // 回调消息类
                    List<String> appNoList = mdmKmisPsList.stream().map(MdmKmisPs::getAppNo).distinct().toList();
                    if (psMapper.saveOrUpdateBatch(mdmKmisPsList) >= 0) {
                        appNoList.forEach(appNo -> aHeaders.add(getHeaderJsonObject(appNo, KmisConstant.MESSAGE_CODE_SUCCESS, "入库成功！")));
                        // 推送CCP2
                        Ccp2Util.callCcp2Service(KmisConstant.DIFF_CCP2_URL_PS,
                                null,
                                JSONUtil.toJsonStr(data, jsonConfig));
                    } else {
                        appNoList.forEach(appNo -> aHeaders.add(getHeaderJsonObject(appNo, KmisConstant.MESSAGE_CODE_ERROR, "批量入库失败！")));
                    }
                } catch (Exception e) {
                    log.error("处理价策数据异常：{}", e.getMessage());
                    priceList.stream()
                            .map(KmisPriceStrategyItemVo::getApplyNo)
                            .distinct()
                            .forEach(appNo -> aHeaders.add(getHeaderJsonObject(appNo, KmisConstant.MESSAGE_CODE_ERROR, "处理价策数据异常！")));
                }
            }
        }

        // 回调KMIS接收情况
        toKims.set("headers", aHeaders);
        String jsonBody = toKims.toString();
        String url;
        if (isMdp) {
            url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + DictConstant.URL_BACK_MDP_PS);
        } else {
            url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + DictConstant.URL_BACK_PS);
        }
        if (StringUtils.isEmpty(url)) {
            log.error("获取回写价策接收地址{}失败：！", CacheConstants.SYS_CONFIG_KEY + DictConstant.URL_BACK_PS);
            return;
        }
        //请求头
        Map<String, String> header = new HashMap<>();
        // 设置头部信息
        String uuid = IdUtil.fastUUID();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        // 调用
        String result = httpMuleService.doPost(url, jsonBody, header, KmisConstant.KMIS_DATA_TYPE_PS, InterfaceType.KMIS_MDM);
        log.error("推送KMIS回写价策返回消息trans_id：{}，返回内容：{} 推送消息：{}", uuid, result, jsonBody);
    }

    @Override
    public List<MdmKmisPs> searchRppiData(SpreadPsFilterVo filter) {
        boolean bKdgrp = StringUtils.isNotEmpty(filter.getKdgrp());
        List<String> mrtlList = filter.getMrtlList();
        // 订单创建日期清单
        List<Date> salesOrderDateList = filter.getSalesOrderDateList();
        LambdaQueryWrapper<MdmKmisPs> qw = new LambdaQueryWrapper<MdmKmisPs>()
                .eq(MdmKmisPs::getVkorg, filter.getVkorg())
                .and(o -> {
                    o.or(bKdgrp, i -> i.eq(MdmKmisPs::getKdgrp, filter.getKdgrp()));
                    o.or().eq(MdmKmisPs::getCust, filter.getCust());
                })
                .and(CollUtil.isNotEmpty(mrtlList), o -> ListUtil.partition(mrtlList, 1000).forEach(sublist -> o.or().in(MdmKmisPs::getMatnr, sublist)));
        if (CollUtil.isNotEmpty(salesOrderDateList)) {
            Date startDate;
            Date endDate;
            if (salesOrderDateList.size() == 1) {
                startDate = salesOrderDateList.getFirst();
                qw.le(MdmKmisPs::getStartDate, startDate);
                qw.ge(MdmKmisPs::getEndDate, startDate);
            } else {
                // 对日期进行排序
                salesOrderDateList.sort(Date::compareTo);
                startDate = salesOrderDateList.getFirst();
                endDate = salesOrderDateList.getLast();
                qw.le(MdmKmisPs::getStartDate, startDate);
                qw.ge(MdmKmisPs::getEndDate, endDate);
            }
        }
        // 过滤非实销实补价策
        qw.notIn(MdmKmisPs::getLittleClassId, KmisConstant.SPREAD_PS_EXCLUDE_LITTLE_CLASS);
        return Optional.ofNullable(psMapper.selectList(qw)).orElse(Collections.emptyList());
    }

    @Override
    public void receiveData(KmisPriceStrategyVo data) {
        RabbitmqMessageEntity<KmisPriceStrategyVo> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("接收KMIS和中台价策");
        messageEntity.setRoutingKey(RabbitmqAcrcNotifyAcctConfig.ROUTING_KEY_NOTIFY_ACCT);
        messageEntity.setData(data);
        priceStrategyProducer.sendMessage(messageEntity);
    }

    /**
     * @Description 转换入库数据
     * @param data 接口传输原始数据
     * @return java.util.List<cn.wilmar.diff.api.domain.MdmKmisPs>
     * @Author xinpu
     * @Date 2024-03-12 2:03
     */
    private List<MdmKmisPs> convertPsData(KmisPriceStrategyVo data) {
        List<MdmKmisPs> output = new ArrayList<>();
        String batch = data.getBatch();
        String stimeStamp = data.getTimestamp();
        int rowNum = 1;
        for (KmisPriceStrategyItemVo itemvo : data.getPricing()) {
            MdmKmisPs ps = new MdmKmisPs();
            // 批次号，行项目编号，传输时间戳，申请人，申请单号-价策单号，销售组织，零售商系统代码：所属系统，所属系统名称
            ps.setBatchId(batch);
            ps.setRowNum(rowNum++);
            ps.setSTimeStamp(strToTimeStamp(stimeStamp));
            ps.setApplicant(itemvo.getApplicant());
            ps.setAppNo(itemvo.getApplyNo());
            ps.setVkorg(itemvo.getSalesOrg());
            ps.setKdgrp(itemvo.getDealerCode());
            ps.setKtext(itemvo.getDealerName());
            // 客户代码，客户代码名称，送达方代码，送达方名称，开始时间：开始日期，结束时间：结束日期，
            ps.setCust(itemvo.getCustomerCode());
            ps.setCustTxt(itemvo.getCustomerName());
            ps.setSendTo(itemvo.getShiptoCode());
            ps.setSendToTxt(itemvo.getShiptoName());
            ps.setStartDate(itemvo.getStartDate());
            ps.setEndDate(itemvo.getEndDate());
            // 产品SAP代码：物料编码，产品名称，限量：申请数量（箱），基准KA价（箱），基准KA价（瓶）
            ps.setMatnr(itemvo.getMaterialCode());
            ps.setMaktx(itemvo.getMaterialName());
            ps.setPsLimit(itemvo.getLimit());
            ps.setKaBasicBox(itemvo.getKaBasePriceBox());
            ps.setKaBasicBottle(itemvo.getKaBasePriceBottle());
            // 特供KA价（箱），特供KA价（瓶），分公司承担（Y601)：活动力度（箱），工厂承担（KD18），溢价承担，产品线编码，
            ps.setKaSpecialBox(itemvo.getKaSpecialPriceBox());
            ps.setKaSpecialBottle(itemvo.getKaSpecialPriceBottle());
            ps.setY601(itemvo.getPriceY601());
            ps.setKd18(itemvo.getPriceKD18());
            ps.setPremium(itemvo.getPremium());
            ps.setPrdlineId(itemvo.getProdlineId());
            // 产品线名称，费用投入中类编码，费用投入中类名称，费用投入小类编码，费用投入小类名称，
            ps.setPrdlineTxt(itemvo.getProdlineName());
            ps.setMiddleClassId(itemvo.getMiddleClassId());
            ps.setMiddleClassTxt(itemvo.getMiddleClassName());
            ps.setLittleClassId(itemvo.getLittleClassId());
            ps.setLittleClassTxt(itemvo.getLittleClassName());
            // 最小可卖单位系数，特价金额：日志ID
            ps.setMiniSellUnit(itemvo.getMinimumSellUnit());
            ps.setBargainAmount(itemvo.getSpecialPriceAmount());
            // 价策申请时间-111912新增，业态编码-119299新增，业态描述-119299新增
            ps.setApplicationDate(itemvo.getApplicationDate());
            ps.setOperationType(itemvo.getCustSubset());
            // CNEPM-157797 直销错扣加价 特价指引加价力度, 是否限量
            ps.setPmStrength(itemvo.getPmStrength());
            ps.setIsLimitQuantity(itemvo.getIsLimitQuantity());
            output.add(ps);
        }
        return output;
    }

    /**
     * @Description 转换KMIS时间戳
     * @param sTimestamp kmis时间戳
     * @return java.sql.Timestamp
     * @Author xinpu
     * @Date 2024-03-12 2:23
     */
    private Timestamp strToTimeStamp(String sTimestamp) {
        int length = sTimestamp.length();
        if (length > 14) {
            TemporalAccessor parse = kmisFormatter.parse(sTimestamp, new ParsePosition(0));
            LocalDateTime localDateTime1 = LocalDateTime.from(parse);
            return Timestamp.valueOf(localDateTime1);
        }
        return null;
    }

    /**
     * @Description 价策单必输字段检查
     * @param psBean 价策单
     * @param isMdp 是否中台
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-29 14:30
     */
    private String checkPsData(final KmisPriceStrategyItemVo psBean, boolean isMdp) {
        // 返回的是检查失败的消息，为空则表示检查通过
        if (null == psBean) {
            return "价策对象不能为null";
        }
        // 1.零售商系统代码、客户代码、送达方代码 ：申请送达方 三组都传；申请客户传系统和客户；申请系统 就只传系统
        if (StringUtils.isNotEmpty(psBean.getShiptoCode()) && StringUtils.isEmpty(psBean.getCustomerCode())) {
            return "送达方有值时，客户编码不能为空";
        }
        if (isMdp) {
            // 中台校验逻辑
            return checkRequiredFieldsForMdp(psBean);
        }
        // 走kmis的逻辑
        // 2.必输字段检查和特殊字段检查
        return checkRequiredFields(psBean);
    }

    private String checkRequiredFieldsForMdp(KmisPriceStrategyItemVo psBean) {
        // 必输字段检查：销售组织，申请人，价策单号，系统编码，开始时间，结束时间，物料编码，物料名称，
        // limit-限量（箱）可为0，对应的特价金额也允许为0
        // 基准KA价（箱），基准KA价（瓶），特供KA价（箱），特供KA价（瓶），分公司承担（Y601），
        // 产品线编码，产品线名称，费用投入小类编码，费用投入小类名称， 最小可卖单位系数，价策申请时间，
        if (StringUtils.isEmpty(psBean.getSalesOrg())) {
            return "销售组织不能为空";
        }
        if (StringUtils.isEmpty(psBean.getApplicant())) {
            return "申请人不能为空";
        }
        if (StringUtils.isEmpty(psBean.getApplyNo())) {
            return "价策单号不能为空";
        }
        if (StringUtils.isEmpty(psBean.getDealerCode())) {
            return "零售商系统代码不能为空";
        }
        if (null == psBean.getStartDate()) {
            return "开始时间不能为空";
        }
        if (null == psBean.getEndDate()) {
            return "结束时间不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMaterialCode())) {
            return "物料编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMaterialName())) {
            return "物料名称不能为空";
        }
        if (null == psBean.getLimit()) {
            return "限量不能为空";
        }
        if (!isNotNullOrZero(psBean.getKaSpecialPriceBox())) {
            return "特供KA价（箱）不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getKaSpecialPriceBottle())) {
            return "特供KA价（瓶）不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getPriceY601())) {
            return "分公司承担（Y601)不能为空或0";
        }
        if (StringUtils.isEmpty(psBean.getProdlineId())) {
            return "产品线编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getProdlineName())) {
            return "产品线名称不能为空";
        }
        if (StringUtils.isEmpty(psBean.getLittleClassId())) {
            return "费用投入小类编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getLittleClassName())) {
            return "费用投入小类名称不能为空";
        }
        if (!isNotNullOrZero(psBean.getMinimumSellUnit())) {
            return "最小可卖单位系数不能为空或0";
        }
        if (null == psBean.getSpecialPriceAmount()) {
            return "特价金额不能为空";
        }
        if (null == psBean.getApplicationDate()) {
            return "价策申请时间不能为空";
        }
        // 实销实补特有校验
        checkSpecialConditions(psBean);
        return null;
    }

    private String checkRequiredFields(KmisPriceStrategyItemVo psBean) {
        // 必输字段检查
        if (StringUtils.isEmpty(psBean.getSalesOrg())) {
            return "销售组织不能为空";
        }
        if (StringUtils.isEmpty(psBean.getApplicant())) {
            return "申请人不能为空";
        }
        if (StringUtils.isEmpty(psBean.getApplyNo())) {
            return "价策单号不能为空";
        }
        if (StringUtils.isEmpty(psBean.getDealerCode())) {
            return "零售商系统代码不能为空";
        }
        if (null == psBean.getStartDate()) {
            return "开始时间不能为空";
        }
        if (null == psBean.getEndDate()) {
            return "结束时间不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMaterialCode())) {
            return "物料编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMaterialName())) {
            return "物料名称不能为空";
        }
        if (!isNotNullOrZero(psBean.getLimit())) {
            return "限量不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getKaSpecialPriceBox())) {
            return "特供KA价（箱）不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getKaSpecialPriceBottle())) {
            return "特供KA价（瓶）不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getPriceY601())) {
            return "分公司承担（Y601)不能为空或0";
        }
        if (StringUtils.isEmpty(psBean.getProdlineId())) {
            return "产品线编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getProdlineName())) {
            return "产品线名称不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMiddleClassId())) {
            return "费用投入中类编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getMiddleClassName())) {
            return "费用投入中类名称不能为空";
        }
        if (StringUtils.isEmpty(psBean.getLittleClassId())) {
            return "费用投入小类编码不能为空";
        }
        if (StringUtils.isEmpty(psBean.getLittleClassName())) {
            return "费用投入小类名称不能为空";
        }
        if (!isNotNullOrZero(psBean.getMinimumSellUnit())) {
            return "最小可卖单位系数不能为空或0";
        }
        if (!isNotNullOrZero(psBean.getSpecialPriceAmount())) {
            return "特价金额不能为空";
        }
        if (null == psBean.getApplicationDate()) {
            return "价策申请时间不能为空";
        }
        // 实销实补特有校验
        return checkSpecialConditions(psBean);
    }

    private String checkSpecialConditions(KmisPriceStrategyItemVo psBean) {
        if (KmisConstant.SPREAD_PS_EXCLUDE_LITTLE_CLASS.contains(psBean.getLittleClassId())) {
            if (!checkDealerFields(psBean)) {
                return "零售商系统不能为空";
            }
            if (!isNotNullOrZero(psBean.getKaBasePriceBox())) {
                return "基准KA价（箱）不能为空或0";
            }
            if (!isNotNullOrZero(psBean.getKaBasePriceBottle())) {
                return "基准KA价（瓶）不能为空或0";
            }
        }
        return null;
    }

    private boolean isNotEmpty(String str) {
        return StringUtils.isNotEmpty(str);
    }

    private boolean isNotNull(Object obj) {
        return obj != null;
    }

    private boolean isNotNullOrZero(BigDecimal number) {
        return number != null && number.signum() != 0;
    }

    private boolean checkDealerFields(KmisPriceStrategyItemVo psBean) {
        return isNotEmpty(psBean.getDealerCode()) &&
                isNotEmpty(psBean.getDealerName());
    }

    private static JSONObject getHeaderJsonObject(String billid, String status, String message) {
        JSONObject oHeader = new JSONObject();
        oHeader.set("billId", billid);
        oHeader.set("status", status);
        oHeader.set("message", message);
        return oHeader;
    }
}




