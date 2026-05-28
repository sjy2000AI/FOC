package cn.wilmar.voucher.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.RemoteAcrcVoucherService;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import cn.wilmar.voucher.constants.BussDataFieldConstants;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.*;
import cn.wilmar.voucher.dto.*;
import cn.wilmar.voucher.enums.BussOprEnum;
import cn.wilmar.voucher.enums.ConditionItemTypeEnum;
import cn.wilmar.voucher.enums.OperateEnum;
import cn.wilmar.voucher.enums.VoucherStatusEnum;
import cn.wilmar.voucher.factory.CalculateFieldValueServiceFactory;
import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import cn.wilmar.voucher.mapper.VoucherDataInfoMapper;
import cn.wilmar.voucher.rabbitmq.VoucherHandleFailNotifyProducer;
import cn.wilmar.voucher.service.*;
import cn.wilmar.voucher.utils.MvelUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Triple;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VoucherDataInfoServiceImpl extends ServiceImpl<VoucherDataInfoMapper, VoucherDataInfo> implements IVoucherDataInfoService {
    /**
     * 凭证模板服务实现
     */
    private final IVoucherTemplateService voucherTemplateService;
    /**
     * 凭证模板内容Service
     */
    private final IVoucherTemplateContentService voucherTemplateContentService;
    /**
     * 计算字段值服务工厂
     */
    private final CalculateFieldValueServiceFactory calculateFieldValueServiceFactory;
    /**
     * 凭证数据信息修改日志Service
     */
    private final IVoucherDataInfoModifyLogService voucherDataInfoModifyLogService;
    /**
     * 业务数据基础服务
     */
    private final IBussDataBaseService bussDataBaseService;
    /**
     * 事务模板
     */
    private final TransactionTemplate transactionTemplate;
    /**
     * 凭证处理失败消息通知生产者
     */
    private final VoucherHandleFailNotifyProducer voucherHandleFailNotifyProducer;
    /**
     * HTTP Mule服务
     */
    private final HttpMuleService httpMuleService;
    private final RemoteAcrcVoucherService remoteAcrcVoucherService;
    private final IVoucherTemplateFieldSetService voucherTemplateFieldSetService;
    private final IVoucherCommonRuleService voucherCommonRuleService;

    private final static String DEFAULT_CREATOR = "epmtooa";

    private final static String OLD_VALUE = "oldValue";

    private final static String FIELD_VALUE = "fieldValue";

    private final static String DATE = "DATE";

    private final static String ZERO = "0";

    private static final long LOCK_KEY_TIME = 10L;
    private static final long LOCK_WAIT_TIME = 1L;
    private static final String LOCK_KEY_PREFIX = "VOUCHER_PUSH_SAP:";
    private final RedissonClient redissonClient;

    /**
     * 凭证推送SAP接口地址
     */
    @Value("${mule.voucherPushSapUrl}")
    private String voucherPushSapUrl;
    /**
     * 凭证结果推送业务系统接口地址
     */
    @Value("${mule.voucherResultPushBussSys}")
    private String voucherResultPushBussSys;

    @Autowired
    public VoucherDataInfoServiceImpl(IVoucherTemplateService voucherTemplateService, IVoucherTemplateContentService voucherTemplateContentService, CalculateFieldValueServiceFactory calculateFieldValueServiceFactory, IVoucherDataInfoModifyLogService voucherDataInfoModifyLogService, @Lazy IBussDataBaseService bussDataBaseService, TransactionTemplate transactionTemplate, VoucherHandleFailNotifyProducer voucherHandleFailNotifyProducer, HttpMuleService httpMuleService, RemoteAcrcVoucherService remoteAcrcVoucherService, IVoucherTemplateFieldSetService voucherTemplateFieldSetService, IVoucherCommonRuleService voucherCommonRuleService, RedissonClient redissonClient) {
        this.voucherTemplateService = voucherTemplateService;
        this.voucherTemplateContentService = voucherTemplateContentService;
        this.calculateFieldValueServiceFactory = calculateFieldValueServiceFactory;
        this.voucherDataInfoModifyLogService = voucherDataInfoModifyLogService;
        this.bussDataBaseService = bussDataBaseService;
        this.transactionTemplate = transactionTemplate;
        this.voucherHandleFailNotifyProducer = voucherHandleFailNotifyProducer;
        this.httpMuleService = httpMuleService;
        this.remoteAcrcVoucherService = remoteAcrcVoucherService;
        this.voucherTemplateFieldSetService = voucherTemplateFieldSetService;
        this.voucherCommonRuleService = voucherCommonRuleService;
        this.redissonClient = redissonClient;
    }

    /**
     * @see #selectById(Long)
     */
    @Slave
    @Override
    public VoucherDataInfo selectById(Long id) {
        VoucherDataInfo voucherDataInfo = this.getById(id);
        VoucherTemplateContent voucherTemplateContent = voucherTemplateContentService.selectById(voucherDataInfo.getTemplateId());
        voucherDataInfo.setVoucherTemplateContent(voucherTemplateContent);
        return voucherDataInfo;
    }

    /**
     * @see #selectList(VoucherDataInfo)
     */
    @Slave
    @Override
    public List<VoucherDataInfo> selectList(VoucherDataInfo voucherDataInfo) {
        return this.baseMapper.selectVoucherDataInfoList(voucherDataInfo);
    }

    /**
     * @see #countByStatus(String)
     */
    @Slave
    @Override
    public List<CodeName> countByStatus(String voucherStatus) {
        return this.baseMapper.countByStatus(voucherStatus);
    }

    /**
     * @see #countList(VoucherDataInfo)
     */
    @Slave
    @Override
    public Long countList(VoucherDataInfo voucherDataInfo) {
        return this.baseMapper.countList(voucherDataInfo);
    }

    /**
     * @see #edit(VoucherDataInfo)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean edit(VoucherDataInfo voucherDataInfo) {
        List<VoucherDataInfoModifyLog> voucherDataInfoModifyLogList = voucherDataInfo.getVoucherDataInfoModifyLogList();
        if (!CollectionUtils.isEmpty(voucherDataInfoModifyLogList)) {
            voucherDataInfoModifyLogList.forEach(voucherDataInfoModifyLog -> {
                voucherDataInfoModifyLog.setVoucherId(voucherDataInfo.getId());
                voucherDataInfoModifyLog.setBusinessId(voucherDataInfo.getBusinessId());
            });
            voucherDataInfoModifyLogService.saveBatch(voucherDataInfoModifyLogList);
        }
        Map<String, Map<String, Map<String, String>>> map = JSONUtil.toBean(voucherDataInfo.getVoucherContent(), Map.class);
        Map<String, Map<String, String>> headMap = map.get(CommonConstants.VOUCHER_HEAD);
        Map<String, String> fieldMap = headMap.get(BussDataFieldConstants.XREF1_HD_FIELD_ID);
        fieldMap.put(OLD_VALUE, fieldMap.get(FIELD_VALUE));
        fieldMap.put(FIELD_VALUE, SecurityUtils.getUsername());
        voucherDataInfo.setVoucherContent(JSONUtil.toJsonStr(map));
        return this.updateById(voucherDataInfo);
    }

    /**
     * @see #gen(List)
     */
    @Override
    public Boolean gen(List<Long> ids) {
        ids.forEach(id -> {
            VoucherDataInfo voucherDataInfo = this.selectById(id);
            if (Objects.isNull(voucherDataInfo)) {
                throw new ServiceException("凭证数据不存在");
            }
            if (!VoucherStatusEnum.GEN_FAIL.getCode().equals(voucherDataInfo.getVoucherStatus())) {
                throw new ServiceException("凭证不是生成失败状态，不能重新生成");
            }
            BussDataBase bussDataBase = bussDataBaseService.getByUuid(voucherDataInfo.getUuid());
            if (Objects.isNull(bussDataBase)) {
                throw new ServiceException("业务数据不存在");
            }
            Boolean isSuccess = this.create(bussDataBase);
            if (!isSuccess) {
                throw new ServiceException("生成凭证失败！");
            }
        });
        return true;
    }

    /**
     * @see #pushSap(List)
     */
    @Override
    public Boolean pushSap(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return true;
        }
        if (ids.size() > 10) {
            throw new ServiceException("推送SAP凭证数据不能超过10条");
        }
        ids.forEach(id -> {
            // 获取锁，获取失败不处理
            String lockKey = LOCK_KEY_PREFIX + id;
            RLock lock = redissonClient.getLock(lockKey);
            try {
                boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
                // 获取失败不处理
                if (!acquired) {
                    log.error("{}获取锁失败，有其他服务正在处理！", lockKey);
                    throw new ServiceException("获取锁失败，有其他服务正在处理！");
                    //return;
                }
            } catch (Exception e) {
                log.error("{}获取锁异常！", lockKey);
                throw new ServiceException("获取锁异常！");
                //return;
            }

            PushSapDataDto pushSapDataDto = new PushSapDataDto();
            VoucherDataInfo voucherDataInfo = this.selectById(id);
            if (!StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.NON_PUSH.getCode())
                    && !StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNT_FAIL.getCode())
                    && !StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.PUSH_FAIL.getCode())) {
                throw new ServiceException("凭证数据状态不是失败，不允许推送SAP");
            }
            String voucherStatus = VoucherStatusEnum.ACCOUNTING.getCode();
            String errMsg = "";
            try {
                voucherDataInfo.setVoucherStatus(VoucherStatusEnum.PUSHING.getCode());
                voucherDataInfo.setErrMsg("");
                this.baseMapper.updateById(voucherDataInfo);
                Map<String, Map<String, Map<String, String>>> map = JSONUtil.toBean(voucherDataInfo.getVoucherContent(), Map.class);
                Map<String, Map<String, String>> headMap = map.get(CommonConstants.VOUCHER_HEAD);
                Map<String, Map<String, String>> detailMap = map.get(CommonConstants.VOUCHER_ITEM);
                // 头部区字段
                List<PushSapDataDto.ItHeader> itHeaderList = new ArrayList<>();
                PushSapDataDto.ItHeader itHeader = new PushSapDataDto.ItHeader();
                headMap.forEach((fieldName, fieldValue) -> {
                    if (StringUtils.equals(fieldName, BussDataFieldConstants.BUDAT_FIELD_ID) && StringUtils.isBlank(fieldValue.get(FIELD_VALUE))) {
                        Map<String, String> fieldMap = headMap.get(BussDataFieldConstants.BUDAT_FIELD_ID);
                        fieldMap.put(FIELD_VALUE, DateUtil.format(new Date(), DatePattern.PURE_DATE_FORMAT));
                    }
                    VoucherTemplateFieldSet voucherTemplateFieldSet = voucherTemplateFieldSetService.selectByFieldId(fieldName, 1);
                    VoucherTemplateContentInfo.VoucherTemplateFieldInfo voucherTemplateFieldInfo = JSONUtil.toBean(fieldValue.toString(), VoucherTemplateContentInfo.VoucherTemplateFieldInfo.class);
                    if (Objects.nonNull(voucherTemplateFieldSet) && StringUtils.isNotBlank(voucherTemplateFieldSet.getSapFieldId())) {
                        Field field = ReflectionUtils.findField(PushSapDataDto.ItHeader.class, voucherTemplateFieldSet.getSapFieldId());
                        if (Objects.nonNull(field)) {
                            String value = this.handleValue(voucherTemplateFieldInfo.getFieldValue(), voucherTemplateFieldSet);
                            ReflectionUtils.makeAccessible(field);
                            ReflectionUtils.setField(field, itHeader, value);
                        }
                    }
                });
                // 固定为id字段
                itHeader.setINTID(voucherDataInfo.getId().toString());
                Date now = new Date();
                if (StringUtils.isBlank(itHeader.getBUDAT())) {
                    itHeader.setBUDAT(DateUtil.format(now, DatePattern.PURE_DATE_FORMAT));
                }
                if (StringUtils.isBlank(itHeader.getBLDAT())) {
                    itHeader.setBLDAT(DateUtil.format(now, DatePattern.PURE_DATE_FORMAT));
                }
                voucherDataInfo.setBusinessApplicationDate(DateUtil.parse(itHeader.getBLDAT(), DatePattern.PURE_DATE_FORMAT));
                voucherDataInfo.setAccountingDate(DateUtil.parse(itHeader.getBUDAT(), DatePattern.PURE_DATE_FORMAT));
                voucherDataInfo.setVoucherContent(JSONUtil.toJsonStr(map));
                itHeaderList.add(itHeader);

                List<PushSapDataDto.ItItem> itItemList = new ArrayList<>();
                Set<String> fieldSet = new HashSet<>();
                // 借方字段
                Map<String, Object> debitMap = JSONUtil.toBean(detailMap.get(CommonConstants.DEBIT).toString(), Map.class);
                debitMap.forEach((no, row) -> {
                    PushSapDataDto.ItItem itItem = new PushSapDataDto.ItItem();
                    Map<String, Object> rowMap = JSONUtil.toBean(row.toString(), Map.class);
                    rowMap.forEach((fieldName, fieldValue) -> {
                        VoucherTemplateFieldSet voucherTemplateFieldSet = voucherTemplateFieldSetService.selectByFieldId(fieldName, 2);
                        if (Objects.nonNull(voucherTemplateFieldSet) && StringUtils.isNotBlank(voucherTemplateFieldSet.getSapFieldId())) {
                            fieldSet.add(voucherTemplateFieldSet.getSapFieldId());
                            Field field = ReflectionUtils.findField(PushSapDataDto.ItItem.class, voucherTemplateFieldSet.getSapFieldId());
                            if (Objects.nonNull(field)) {
                                String value = this.handleValue(fieldValue, voucherTemplateFieldSet);
                                ReflectionUtils.makeAccessible(field);
                                ReflectionUtils.setField(field, itItem, value);
                            }
                        }
                    });
                    itItemList.add(itItem);
                });
                // 贷方字段
                Map<String, Object> creditMap = JSONUtil.toBean(detailMap.get(CommonConstants.CREDIT).toString(), Map.class);
                creditMap.forEach((no, row) -> {
                    PushSapDataDto.ItItem itItem = new PushSapDataDto.ItItem();
                    Map<String, Object> rowMap = JSONUtil.toBean(row.toString(), Map.class);
                    rowMap.forEach((fieldName, fieldValue) -> {
                        VoucherTemplateFieldSet voucherTemplateFieldSet = voucherTemplateFieldSetService.selectByFieldId(fieldName, 2);
                        if (Objects.nonNull(voucherTemplateFieldSet) && StringUtils.isNotBlank(voucherTemplateFieldSet.getSapFieldId())) {
                            fieldSet.add(voucherTemplateFieldSet.getSapFieldId());
                            Field field = ReflectionUtils.findField(PushSapDataDto.ItItem.class, voucherTemplateFieldSet.getSapFieldId());
                            if (Objects.nonNull(field)) {
                                String value = this.handleValue(fieldValue, voucherTemplateFieldSet);
                                ReflectionUtils.makeAccessible(field);
                                ReflectionUtils.setField(field, itItem, value);
                            }
                        }
                    });
                    itItemList.add(itItem);
                });
                for (int i = 0; i < itItemList.size(); i++) {
                    PushSapDataDto.ItItem itItem = itItemList.get(i);
                    fieldSet.forEach(fieldId -> {
                        Field field = ReflectionUtils.findField(PushSapDataDto.ItItem.class, fieldId);
                        if (Objects.nonNull(field)) {
                            ReflectionUtils.makeAccessible(field);
                            if (Objects.isNull(ReflectionUtils.getField(field, itItem))) {
                                ReflectionUtils.setField(field, itItem, "");
                            }
                        }
                    });
//                    itItem.setBUZEI(i + 1 + "");
                    itItem.setINTID(voucherDataInfo.getId().toString());
                }

                pushSapDataDto.setIT_HEADER(itHeaderList);
                pushSapDataDto.setIT_ITEM(itItemList);
                //请求头
                Map<String, String> headers = new HashMap<>();
                headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_FSSC3);
                headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
                headers.put(MuleHeaderContants.SERVICE_NAME, "sendVoucherToSap");
                //调用接口
                String jsonStr = JSONUtil.toJsonStr(pushSapDataDto);
                String respStr = httpMuleService.doPost(voucherPushSapUrl, jsonStr, headers, "推送SAP凭证数据", InterfaceType.VOUCHER_PUSH_SAP);
                if (StringUtils.isNotEmpty(respStr)) {
                    log.error(headers.get(MuleHeaderContants.TRANS_ID) + ", " + respStr);
                    //返回
                    String status = JSONUtil.parse(respStr).getByPath("STATUS", String.class);
                    if (!StringUtils.equals(status, com.ruoyi.common.core.constant.CommonConstants.SUCCESS)) {
                        /*voucherDataInfo.setVoucherStatus(VoucherStatusEnum.PUSH_FAIL.getCode());
                        voucherDataInfo.setErrMsg(respStr);
                        this.baseMapper.updateById(voucherDataInfo);*/
                        voucherStatus = VoucherStatusEnum.PUSH_FAIL.getCode();
                        errMsg = respStr;
                        throw new ServiceException("推送SAP凭证数据失败！" + JSONUtil.parse(respStr));
                    }
                }
                /*voucherDataInfo.setVoucherStatus(VoucherStatusEnum.ACCOUNTING.getCode());
                this.baseMapper.updateById(voucherDataInfo);*/
                voucherStatus = VoucherStatusEnum.ACCOUNTING.getCode();
                errMsg = "";
            } catch (Exception e) {
                voucherStatus = VoucherStatusEnum.ACCOUNT_FAIL.getCode();
                errMsg = e.getMessage();
                // 通知结果给业务系统
                this.pushResultBussSys(voucherDataInfo.getId());
                throw e;
            } finally {
                transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                String finalVoucherStatus = voucherStatus;
                String finalErrMsg = errMsg;
                transactionTemplate.execute(status -> {
                    voucherDataInfo.setVoucherStatus(finalVoucherStatus);
                    voucherDataInfo.setErrMsg(finalErrMsg);
                    this.baseMapper.updateById(voucherDataInfo);
                    return null;
                });
                //释放锁
                if (lock != null && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        });
        return true;
    }

    /**
     * 处理值逻辑
     *
     * @param value                   值
     * @param voucherTemplateFieldSet 字段设置
     * @return String
     */
    private String handleValue(Object value, VoucherTemplateFieldSet voucherTemplateFieldSet) {
        if (Objects.nonNull(value)) {
            String valueStr = value.toString();
            // 日期类型字段处理完yyyyMMdd格式
            if (StringUtils.equals(voucherTemplateFieldSet.getFieldUiType(), DATE) && StringUtils.isNotBlank(valueStr)) {
                valueStr = DateUtil.format(DateUtil.parse(valueStr), DatePattern.PURE_DATE_FORMAT);
            }
            // 长度截取
            if (Objects.nonNull(voucherTemplateFieldSet.getSapFieldLength())) {
                int sapFieldLength = voucherTemplateFieldSet.getSapFieldLength();
                if (sapFieldLength >= 0 && valueStr.length() > sapFieldLength) {
                    valueStr = valueStr.substring(0, sapFieldLength);
                }
            }
            return valueStr;
        }
        return "";
    }

    /**
     * @see #reCalc(Long)
     */
    @Override
    public Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> reCalc(Long id) {
        VoucherDataInfo voucherDataInfo = this.selectById(id);
        if (Objects.isNull(voucherDataInfo)) {
            throw new ServiceException("凭证数据不存在");
        }
        if (!StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.NON_PUSH.getCode())
                && !StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNT_FAIL.getCode())
                && !StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.PUSH_FAIL.getCode())) {
            throw new ServiceException("凭证数据状态不是失败，不允许重新生成");
        }
        BussDataBase bussDataBase = bussDataBaseService.getByUuid(voucherDataInfo.getUuid());
        if (Objects.isNull(bussDataBase)) {
            throw new ServiceException("业务数据不存在");
        }
        if (StringUtils.isBlank(bussDataBase.getCreator())) {
            bussDataBase.setCreator(DEFAULT_CREATOR);
        }
        VoucherTemplate voucherTemplate = voucherTemplateService.matchTemplate(bussDataBase);
        if (Objects.isNull(voucherTemplate)) {
            throw new ServiceException("凭证模板不存在");
        }
        String voucherName = voucherTemplate.getTemplateName();
        Pair<Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo>, Map<String, Object>> pair = this.getFieldInfoMap(bussDataBase, voucherTemplate.getId());
        Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap = pair.getKey();
        AtomicReference<String> companyCode = new AtomicReference<>("");
        // 处理位置为分录区的值，转为list
        fieldInfoMap.forEach((fieldId, fieldInfo) -> {
            if (Objects.isNull(fieldInfo.getFieldValue())) {
                fieldInfo.setFieldValue(fieldInfo.getDefaultValue());
            }
            // 凭证日期特殊处理
            if (fieldId.startsWith(BussDataFieldConstants.BLDAT_FIELD_ID + CommonConstants.DOLLAR)) {
                fieldInfo.setFieldValue(DateUtil.format(new Date(), DatePattern.PURE_DATE_FORMAT));
            }
            // 公司代码特殊处理
            if (fieldId.startsWith(BussDataFieldConstants.COMPANY_CODE_FIELD_ID + CommonConstants.DOLLAR)) {
                companyCode.set(fieldInfo.getFieldValue().toString());
            }
            this.validResult(fieldInfo);
            if (Objects.nonNull(fieldInfo.getFieldValue()) && fieldInfo.getFieldPosition().equals(2) && !(fieldInfo.getFieldValue() instanceof List)) {
                fieldInfo.setFieldValue(List.of(fieldInfo.getFieldValue()));
            }
            if (Objects.nonNull(fieldInfo.getFieldValue()) && fieldInfo.getFieldPosition().equals(1) && (fieldInfo.getFieldValue() instanceof List list)) {
                StringJoiner stringJoiner = new StringJoiner(CommonConstants.COMMA);
                list.forEach(item -> stringJoiner.add(item.toString()));
                fieldInfo.setFieldValue(stringJoiner.toString());
            }
        });
        voucherDataInfo.setVoucherName(voucherName);
        voucherDataInfo.setCompanyCode(companyCode.get());
        String now = DateUtil.now();
        String businessApplicationDate = StringUtils.isNotBlank(bussDataBase.getBusinessApplicationDate()) ? bussDataBase.getBusinessApplicationDate() : now;
        voucherDataInfo.setBusinessApplicationDate(DateUtil.parse(businessApplicationDate));

        Map<String, Object> map = pair.getValue();
        Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> headMap = (Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo>) map.get("1");
        VoucherTemplateContentInfo.VoucherTemplateFieldInfo fieldInfo = headMap.get(BussDataFieldConstants.XREF1_HD_FIELD_ID);
        fieldInfo.setFieldValue(SecurityUtils.getUsername());
        voucherDataInfo.setVoucherContent(JSONUtil.toJsonStr(map));
        voucherDataInfo.setCreator(bussDataBase.getCreator());
        voucherDataInfo.setVoucherStatus(VoucherStatusEnum.NON_PUSH.getCode());
        this.updateById(voucherDataInfo);
        VoucherDataInfoModifyLog voucherDataInfoModifyLog = new VoucherDataInfoModifyLog();
        voucherDataInfoModifyLog.setVoucherId(voucherDataInfo.getId());
        voucherDataInfoModifyLog.setBusinessId(voucherDataInfo.getBusinessId());
        voucherDataInfoModifyLog.setOperate(OperateEnum.RECREATE.getCode());
        voucherDataInfoModifyLogService.save(voucherDataInfoModifyLog);
        return fieldInfoMap;
    }

    @Override
    public void validateRule(VoucherDataInfo voucherDataInfo) {
        VoucherDataInfo voucherDataInfoInDb = this.selectById(voucherDataInfo.getId());
        BussDataBase bussDataBase = bussDataBaseService.getByUuid(voucherDataInfoInDb.getUuid());
        if (Objects.isNull(bussDataBase)) {
            throw new ServiceException("业务数据不存在");
        }
        VoucherTemplate voucherTemplate = voucherTemplateService.matchTemplate(bussDataBase);
        if (Objects.isNull(voucherTemplate)) {
            throw new ServiceException("凭证模板不存在");
        }
        // 通用规则校验类的规则
        List<VoucherCommonRule> voucherCommonRuleList = voucherCommonRuleService.getByTemplateId(voucherTemplate.getId());
        if (CollectionUtils.isEmpty(voucherCommonRuleList)) {
            return;
        }
        List<VoucherCommonRule> checkVoucherCommonRuleList = voucherCommonRuleList.stream().filter(rule -> rule.getRuleType().equals(0)).toList();
        if (CollectionUtils.isEmpty(checkVoucherCommonRuleList)) {
            return;
        }
        List<VoucherDataInfoModifyLog> voucherDataInfoModifyLogList = voucherDataInfo.getVoucherDataInfoModifyLogList();
        if (CollectionUtils.isEmpty(voucherDataInfoModifyLogList)) {
            return;
        }
        voucherDataInfoModifyLogList = voucherDataInfoModifyLogList.stream()
                .filter(log -> log.getOperate().equals(OperateEnum.UPDATE.getCode()))
                .toList();
        if (CollectionUtils.isEmpty(voucherDataInfoModifyLogList)) {
            return;
        }
        // 解析业务数据为Map
        BussDataDetail bussDataDetail = bussDataBase.getBussDataDetail();
        Map<String, Object> flatBussData = bussDataBaseService.covertToMap(bussDataDetail.getContent());
        // 加入凭证头字段
        voucherDataInfoModifyLogList.stream()
                .filter(log -> log.getFieldPosition().equals(1))
                .toList()
                .forEach(log -> flatBussData.put(this.buildHeadFieldKey(log.getFieldId()), log.getValue()));
        // 过滤出分录区数据
        List<VoucherDataInfoModifyLog> detailModifyLogList = voucherDataInfoModifyLogList.stream()
                .filter(log -> log.getFieldPosition().equals(2))
                .toList();

        if (CollectionUtils.isEmpty(detailModifyLogList)) {
            // 执行校验
            checkVoucherCommonRuleList.forEach(rule -> {
                MvelUtils.execute(rule.getRuleExp(), flatBussData);
                if (com.ruoyi.common.core.utils.StringUtils.isNotEmpty(flatBussData.get(MvelUtils.ERR).toString())) {
                    throw new ServiceException(flatBussData.get(MvelUtils.ERR).toString());
                }
            });
        } else {
            // 分录区数据按字段位置、分录类型、分录行号进行分组（这步是为了让fieldId在分组下唯一）
            Map<Triple<Integer, Integer, Integer>, List<VoucherDataInfoModifyLog>> fieldInfoMap = detailModifyLogList.stream()
                    .collect(Collectors.groupingBy(log -> new ImmutableTriple<>(log.getFieldPosition(), log.getType(), log.getPos())));
            // 循环分组数据
            fieldInfoMap.forEach((k, v) -> {
                // 加入凭证分录区字段
                v.forEach(log -> flatBussData.put(log.getFieldId() + CommonConstants.DOLLAR + log.getFieldPosition(), log.getValue()));
                // 执行校验
                checkVoucherCommonRuleList.forEach(rule -> {
                    MvelUtils.execute(rule.getRuleExp(), flatBussData);
                    if (com.ruoyi.common.core.utils.StringUtils.isNotEmpty(flatBussData.get(MvelUtils.ERR).toString())) {
                        throw new ServiceException(flatBussData.get(MvelUtils.ERR).toString());
                    }
                });
            });
        }
    }

    /**
     * @see #pushResultBussSys(Long)
     */
    @Override
    public void pushResultBussSys(Long id) {
        log.info("{}推送凭证结果到业务系统！", id);
        VoucherDataInfo voucherDataInfo = this.selectById(id);
        if (Objects.isNull(voucherDataInfo)) {
            throw new ServiceException("凭证数据不存在");
        }
        PushBussSysDataDto pushBussSysDataDto = this.buildPushBussSysDataDto(voucherDataInfo);
        log.info("推送凭证结果到业务系统参数：{}", pushBussSysDataDto);
        if (StringUtils.equals(pushBussSysDataDto.getTarget(), MuleHeaderContants.SYS_CCP)) {
            log.info("推送凭证结果{}到CCP3！", pushBussSysDataDto);
            // 调用feign接口通知业务系统
            R<Boolean> r = remoteAcrcVoucherService.receiveVoucher(pushBussSysDataDto, SecurityConstants.INNER);
            log.info("推送凭证结果{}到CCP3返回：{}", pushBussSysDataDto, r);
            if (R.isError(r)) {
                log.error("推送凭证结果到业务系统失败！{}", r.getMsg());
                //throw new ServiceException("推送凭证到业务系统失败！" + r.getMsg());
            }
        } else if (StringUtils.equals(pushBussSysDataDto.getTarget(), MuleHeaderContants.SYS_FSSC3)) {
            // todo 调用feign接口通知业务系统
        } else {
            // 调用mule接口通知业务系统
            //请求头
            Map<String, String> headers = new HashMap<>();
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(pushBussSysDataDto);
            String respStr = httpMuleService.doPost(voucherResultPushBussSys, jsonStr, headers, "推送凭证到业务系统", InterfaceType.VOUCHER_SEND_BACK_BUSS);
            if (StringUtils.isNotEmpty(respStr)) {
                log.error(headers.get(MuleHeaderContants.TRANS_ID) + ", " + respStr);
                //返回
                String status = JSONUtil.parse(respStr).getByPath("status", String.class);
                if (!StringUtils.equals(status, com.ruoyi.common.core.constant.CommonConstants.SUCCESS)) {
                    log.error("推送凭证到业务系统失败！{}", JSONUtil.parse(respStr).getByPath("message", String.class));
                    //throw new ServiceException("推送凭证到业务系统失败！" + JSONUtil.parse(respStr).getByPath("message", String.class));
                }
            }
        }
    }

    /**
     * @see #revBussOpr(BussOperatorDto)
     */
    @Override
    public Boolean revBussOpr(BussOperatorDto bussOperatorDto) {
        VoucherDataInfo voucherDataInfo = this.lambdaQuery().eq(VoucherDataInfo::getUuid, bussOperatorDto.uuid()).one();
        if (Objects.isNull(voucherDataInfo)) {
            throw new ServiceException("凭证数据不存在");
        }
        if (BussOprEnum.PUSH.getValue().equals(bussOperatorDto.operator())) {
            if (!StringUtils.equalsAny(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.NON_PUSH.getCode(), VoucherStatusEnum.PUSH_FAIL.getCode(), VoucherStatusEnum.ACCOUNT_FAIL.getCode())) {
                throw new ServiceException("凭证数据状态不能推送sap");
            }
            this.pushSap(List.of(voucherDataInfo.getId()));
        }
        if (BussOprEnum.DEL.getValue().equals(bussOperatorDto.operator())) {
            this.baseMapper.deleteById(voucherDataInfo.getId());
        }
        return true;
    }

    /**
     * @see #revSapVoucherResult(List)
     */
    @Override
    public Boolean revSapVoucherResult(List<VoucherPostingResultDTO> voucherPostingResultDTOList) {
        if (CollectionUtils.isEmpty(voucherPostingResultDTOList)) {
            return true;
        }
        VoucherPostingResultDTO voucherPostingResultDTO = voucherPostingResultDTOList.getFirst();

        VoucherDataInfo voucherDataInfo = this.getById(Long.parseLong(voucherPostingResultDTO.getINTID()));
        if (com.ruoyi.common.core.constant.CommonConstants.SUCCESS.equals(voucherPostingResultDTO.getSTATUS())) {
            voucherDataInfo.setVoucherStatus(VoucherStatusEnum.ACCOUNT_SUCCESS.getCode());
            voucherDataInfo.setVoucherCode(voucherPostingResultDTO.getDOC_NUMBER());
            voucherDataInfo.setVoucherYear(voucherPostingResultDTO.getDOC_YEAR());
            voucherDataInfo.setErrMsg("");
        } else {
            voucherDataInfo.setVoucherStatus(VoucherStatusEnum.ACCOUNT_FAIL.getCode());
            voucherDataInfo.setErrMsg(voucherPostingResultDTO.getMESSAGE());
        }
        // 更新凭证数据
        this.baseMapper.updateById(voucherDataInfo);
        // 通知结果给业务系统
        this.pushResultBussSys(voucherDataInfo.getId());
        return true;
    }

    /**
     * 构建推送业务系统凭证数据
     *
     * @param voucherDataInfo 凭证数据
     * @return PushBussSysDataDto
     */
    private PushBussSysDataDto buildPushBussSysDataDto(VoucherDataInfo voucherDataInfo) {
        BussDataBase bussDataBase = bussDataBaseService.getByUuid(voucherDataInfo.getUuid());
        PushBussSysDataDto pushBussSysDataDto = new PushBussSysDataDto();
        pushBussSysDataDto.setServiceName("voucherSendBack");
        pushBussSysDataDto.setTarget(bussDataBase.getSourceSys());
        PushBussSysDataDto.Result result = new PushBussSysDataDto.Result();
        BeanUtils.copyProperties(voucherDataInfo, result);
        result.setVoucherId(voucherDataInfo.getId());

        this.setVoucherDataInfoDetail(result, voucherDataInfo);
        pushBussSysDataDto.setBody(result);
        return pushBussSysDataDto;
    }

    /**
     * 设置凭证明细
     *
     * @param result          推送业务系统凭证数据
     * @param voucherDataInfo 凭证数据
     */
    private void setVoucherDataInfoDetail(PushBussSysDataDto.Result result, VoucherDataInfo voucherDataInfo) {
        if (StringUtils.isNotBlank(voucherDataInfo.getVoucherContent())) {
            Map<String, Map<String, Map<String, String>>> map = JSONUtil.toBean(voucherDataInfo.getVoucherContent(), Map.class);
            Map<String, Map<String, String>> detailMap = map.get(CommonConstants.VOUCHER_ITEM);
            if (Objects.nonNull(detailMap)) {
                // 借方字段
                if (Objects.nonNull(detailMap.get(CommonConstants.DEBIT))) {
                    List<Map<String, Object>> debitDetailList = new ArrayList<>();
                    Map<String, Object> debitMap = JSONUtil.toBean(detailMap.get(CommonConstants.DEBIT).toString(), Map.class);
                    debitMap.forEach((no, row) -> {
                        Map<String, Object> rowMap = JSONUtil.toBean(row.toString(), Map.class);
                        debitDetailList.add(rowMap);
                    });
                    result.setDebitDetailList(debitDetailList);
                }
                // 贷方字段
                if (Objects.nonNull(detailMap.get(CommonConstants.CREDIT))) {
                    List<Map<String, Object>> creditDetailList = new ArrayList<>();
                    Map<String, Object> creditMap = JSONUtil.toBean(detailMap.get(CommonConstants.CREDIT).toString(), Map.class);
                    creditMap.forEach((no, row) -> {
                        Map<String, Object> rowMap = JSONUtil.toBean(row.toString(), Map.class);
                        creditDetailList.add(rowMap);
                    });
                    result.setCreditDetailList(creditDetailList);
                }
            }
        }
    }

    /**
     * @see #create(BussDataBase)
     */
    @Override
    public Boolean create(BussDataBase bussDataBase) {
        VoucherDataInfo voucherDataInfo = this.lambdaQuery()
                .eq(VoucherDataInfo::getBusinessId, bussDataBase.getBusinessId())
                .one();
        // 凭证数据存在时，推送中、记账中、记账成功时，不处理
        if (Objects.nonNull(voucherDataInfo)
                && (StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.PUSHING.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNTING.getCode())
                || StringUtils.equals(voucherDataInfo.getVoucherStatus(), VoucherStatusEnum.ACCOUNT_SUCCESS.getCode()))
        ) {
            log.info("业务单据{}已存在凭证数据，状态为{}，不处理", bussDataBase.getBusinessId(), voucherDataInfo.getVoucherStatus());
            return true;
        }
        if (Objects.isNull(voucherDataInfo)) {
            voucherDataInfo = new VoucherDataInfo();
        }
        String errorMsg = "";
        String voucherStatus = VoucherStatusEnum.NON_PUSH.getCode();
        String voucherName = "";
        try {
            if (StringUtils.isBlank(bussDataBase.getCreator())) {
                bussDataBase.setCreator(DEFAULT_CREATOR);
            }
            // 1.根据业务数据找到凭证配置模板
            VoucherTemplate voucherTemplate = voucherTemplateService.matchTemplate(bussDataBase);
            if (Objects.isNull(voucherTemplate)) {
                log.error("业务单据{}未匹配到模板：{}", bussDataBase.getBusinessId(), bussDataBase);
                throw new ServiceException("凭证模板不存在");
            }
            voucherName = voucherTemplate.getTemplateName();
            Pair<Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo>, Map<String, Object>> pair = this.getFieldInfoMap(bussDataBase, voucherTemplate.getId());
            Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap = pair.getKey();
            AtomicReference<String> companyCode = new AtomicReference<>("");
            fieldInfoMap.forEach((fieldId, fieldInfo) -> {
                if (Objects.isNull(fieldInfo.getFieldValue())) {
                    fieldInfo.setFieldValue(fieldInfo.getDefaultValue());
                }
                // 凭证日期特殊处理
                if (fieldId.startsWith(BussDataFieldConstants.BLDAT_FIELD_ID + CommonConstants.DOLLAR)) {
                    fieldInfo.setFieldValue(DateUtil.format(new Date(), DatePattern.PURE_DATE_FORMAT));
                }
                // 公司代码特殊处理
                if (fieldId.startsWith(BussDataFieldConstants.COMPANY_CODE_FIELD_ID + CommonConstants.DOLLAR)) {
                    companyCode.set(fieldInfo.getFieldValue().toString());
                }
                this.validResult(fieldInfo);
                if (Objects.nonNull(fieldInfo.getFieldValue()) && fieldInfo.getFieldPosition().equals(2) && !(fieldInfo.getFieldValue() instanceof List)) {
                    fieldInfo.setFieldValue(List.of(fieldInfo.getFieldValue()));
                }
                if (Objects.nonNull(fieldInfo.getFieldValue()) && fieldInfo.getFieldPosition().equals(1) && (fieldInfo.getFieldValue() instanceof List list)) {
                    StringJoiner stringJoiner = new StringJoiner(CommonConstants.COMMA);
                    list.forEach(item -> stringJoiner.add(item.toString()));
                    fieldInfo.setFieldValue(stringJoiner.toString());
                }
            });
            voucherDataInfo.setVoucherContent(JSONUtil.toJsonStr(pair.getValue()));
            voucherDataInfo.setTemplateId(voucherTemplate.getId());
            voucherDataInfo.setCompanyCode(companyCode.get());
        } catch (Exception e) {
            log.error("业务单据{}凭证数据生成错误{}", bussDataBase.getBusinessId(), e.getMessage(), e);
            errorMsg = e.getMessage();
            voucherStatus = VoucherStatusEnum.GEN_FAIL.getCode();
        }
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        String finalVoucherStatus = voucherStatus;
        String finalErrorMsg = errorMsg;
        VoucherDataInfo finalVoucherDataInfo = voucherDataInfo;
        String finalVoucherName = voucherName;
        transactionTemplate.execute(status -> {
            // 保存凭证数据
            finalVoucherDataInfo.setVoucherName(finalVoucherName);
            finalVoucherDataInfo.setVoucherType(bussDataBase.getVoucherType());
            finalVoucherDataInfo.setVoucherStatus(finalVoucherStatus);
            finalVoucherDataInfo.setCreator(bussDataBase.getCreator());
            finalVoucherDataInfo.setAccountingSys(bussDataBase.getAccountingSys());
            finalVoucherDataInfo.setBusinessId(bussDataBase.getBusinessId());
            finalVoucherDataInfo.setBusinessName(bussDataBase.getBusinessName());
            String now = DateUtil.now();
            String businessApplicationDate = StringUtils.isNotBlank(bussDataBase.getBusinessApplicationDate()) ? bussDataBase.getBusinessApplicationDate() : now;
            finalVoucherDataInfo.setBusinessApplicationDate(DateUtil.parse(businessApplicationDate));
            finalVoucherDataInfo.setErrMsg(finalErrorMsg);
            finalVoucherDataInfo.setUuid(bussDataBase.getUuid());
            this.saveOrUpdate(finalVoucherDataInfo);
            return null;
        });
        this.pushResultBussSys(finalVoucherDataInfo.getId());
        // 如果有立即推送标识且凭证数据生成成功，则推送 SAP
        if (bussDataBase.isPushSapAfterGen() && StringUtils.equals(voucherStatus, VoucherStatusEnum.NON_PUSH.getCode())) {
            this.pushSap(List.of(finalVoucherDataInfo.getId()));
        }
        if (StringUtils.equals(voucherStatus, VoucherStatusEnum.GEN_FAIL.getCode())) {
            RabbitmqMessageEntity<VoucherDataInfo> messageEntity = new RabbitmqMessageEntity<>();
            messageEntity.setMessageId(IdUtil.fastUUID());
            messageEntity.setTimestamp(DateUtil.now());
            messageEntity.setServiceName("生成凭证数据失败通知");
            messageEntity.setRoutingKey("gen.fail.mail.notify");
            messageEntity.setData(finalVoucherDataInfo);
            voucherHandleFailNotifyProducer.send(messageEntity);
        }
        return !StringUtils.equals(voucherStatus, VoucherStatusEnum.GEN_FAIL.getCode());
    }

    /**
     * 获取分录区行数据
     *
     * @param fieldInfoMap 字段信息
     * @return 分录区行数据
     */
    private static Map<String, Object> getHead(Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> head = new HashMap<>();
        result.put(CommonConstants.VOUCHER_HEAD, head);
        List<String> headList = fieldInfoMap.keySet().stream()
                .filter(k -> {
                    String[] arr = k.split("\\$");
                    return arr.length == 2;
                })
                .collect(Collectors.toList());
        headList.forEach(k -> {
            String[] arr = k.split("\\$");
            head.put(arr[0], fieldInfoMap.get(k));
        });
        return result;
    }

    /**
     * 获取分录区行数据
     *
     * @param fieldInfoMap 字段信息
     * @return 分录区行数据
     */
    private static Map<String, Map<String, Map<String, Object>>> getRowList(Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap) {
        // 借贷方
        Map<String, List<String>> typeMap = fieldInfoMap.keySet().stream()
                .filter(k -> {
                    String[] arr = k.split("\\$");
                    return arr.length > 3;
                })
                .collect(Collectors.groupingBy(k -> {
                    String[] arr = k.split("\\$");
                    return arr[2];
                }));
        Map<String, Map<String, Map<String, Object>>> result = new HashMap<>();
        typeMap.forEach((k, list) -> {
            Map<String, List<String>> lineMap = list.stream().collect(Collectors.groupingBy(v -> {
                String[] arr = v.split("\\$");
                return arr[3];
            }));
            Map<String, Map<String, Object>> map = new HashMap<>();
            lineMap.forEach((lineNo, fieldIdList) -> {
                Integer maxLength = getMaxLength(fieldIdList, fieldInfoMap);
                for (int i = 0; i < maxLength; i++) {
                    Map<String, Object> row = new HashMap<>();
                    for (String s : fieldIdList) {
                        Object o2 = fieldInfoMap.get(s).getFieldValue();
                        if (Objects.isNull(o2)) {
                            row.put(s, null);
                        } else {
                            if (o2 instanceof List arr) {
                                if (arr.size() > i) {
                                    row.put(s, arr.get(i));
                                } else {
                                    row.put(s, arr.getLast());
                                }
                            } else {
                                row.put(s, o2);
                            }
                        }
                    }
                    // 特殊处理，去掉金额为0或者空的分录行
                    List<Object> amountList = getFieldValuesByPrefix(row, BussDataFieldConstants.AMOUNT_FIELD_ID + CommonConstants.DOLLAR);
                    if (!amountList.isEmpty() && amountList.stream().allMatch(o -> Objects.nonNull(o) && !ZERO.equals(o.toString()))) {
                        map.put(i + "", row);
                    }
                }
            });
            result.put(k, map);
        });
        return result;
    }

    /**
     * 获取分录区字段最大长度数组长度
     *
     * @param keys         键
     * @param fieldInfoMap 数据
     * @return 最大长度
     */
    private static Integer getMaxLength(List<String> keys, Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap) {
        int size = 1;
        for (String key : keys) {
            VoucherTemplateContentInfo.VoucherTemplateFieldInfo fieldInfo = fieldInfoMap.get(key);
            Object obj = fieldInfo.getFieldValue();
            if (obj instanceof List list) {
                List list1 = (List) list.stream().filter(Objects::nonNull).collect(Collectors.toList());
                if (list1.size() > size) {
                    size = list1.size();
                }
            }
        }
        return size;
    }

    public static void main(String[] args) {
        Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap = new HashMap<>();
        fieldInfoMap.put("field1$2$1$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field1", "字段1", 2, "11", true, List.of("11"), "field1"));
        fieldInfoMap.put("field2$2$1$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field2", "字段2", 2, "22", true, List.of("22"), "field2"));
        fieldInfoMap.put("field3$2$1$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field3", "字段3", 2, "33", true, List.of("33"), "field3"));
        fieldInfoMap.put("field4$2$1$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field4", "字段4", 2, "44", true, List.of("44"), "field4"));
        fieldInfoMap.put("field5$2$1$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));


        fieldInfoMap.put("field1$2$1$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field1", "字段1", 2, "11", true, List.of("11"), "field1"));
        fieldInfoMap.put("field2$2$1$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field2", "字段2", 2, "22", true, List.of("22"), "field2"));
        fieldInfoMap.put("field3$2$1$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field3", "字段3", 2, "33", true, List.of("33"), "field3"));
        fieldInfoMap.put("field4$2$1$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field4", "字段4", 2, "44", true, List.of("44"), "field4"));
        fieldInfoMap.put("field5$2$1$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));

        fieldInfoMap.put("field1$2$1$3", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field1", "字段1", 2, "11", true, List.of("999"), "field1"));
        fieldInfoMap.put("field2$2$1$3", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field2", "字段2", 2, "22", true, List.of("888"), "field2"));
        fieldInfoMap.put("field3$2$1$3", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field3", "字段3", 2, "33", true, List.of("777"), "field3"));
        fieldInfoMap.put("field4$2$1$3", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field4", "字段4", 2, "44", true, List.of("666"), "field4"));
        fieldInfoMap.put("field5$2$1$3", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55555"), "field5"));

        fieldInfoMap.put("field5$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));
        fieldInfoMap.put("field6$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));
        fieldInfoMap.put("field7$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));

        fieldInfoMap.put("field1$2$2$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field1", "字段1", 2, "11", true, List.of("11"), "field1"));
        fieldInfoMap.put("field2$2$2$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field2", "字段2", 2, "22", true, List.of("22"), "field2"));
        fieldInfoMap.put("field3$2$2$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field3", "字段3", 2, "33", true, List.of("33"), "field3"));
        fieldInfoMap.put("field4$2$2$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field4", "字段4", 2, "44", true, List.of("66"), "field4"));
        fieldInfoMap.put("field5$2$2$1", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));

        fieldInfoMap.put("field1$2$2$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field1", "字段1", 2, "11", true, List.of("11"), "field1"));
        fieldInfoMap.put("field2$2$2$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field2", "字段2", 2, "22", true, List.of("22"), "field2"));
        fieldInfoMap.put("field3$2$2$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field3", "字段3", 2, "33", true, List.of("33"), "field3"));
        fieldInfoMap.put("field4$2$2$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field4", "字段4", 2, "44", true, List.of("44"), "field4"));
        fieldInfoMap.put("field5$2$2$2", new VoucherTemplateContentInfo.VoucherTemplateFieldInfo("field5", "字段5", 2, "55", true, List.of("55"), "field5"));

        List<VoucherTemplateContentInfo.SettingData> extraVoucherSettingData = new ArrayList<>();
        VoucherTemplateContentInfo.SettingData settingData1 = new VoucherTemplateContentInfo.SettingData();
        settingData1.setName("借方");
        settingData1.setType(1);
        settingData1.setMergeExtra(true);
        settingData1.setMergeExtraColumns(List.of("field1", "field2", "field3"));
        settingData1.setJoinExtraColumns(List.of("field4", "field5"));
        settingData1.setSumExtraColumns(List.of("field5"));
        extraVoucherSettingData.add(settingData1);
        VoucherTemplateContentInfo.SettingData settingData2 = new VoucherTemplateContentInfo.SettingData();
        settingData2.setName("借方");
        settingData2.setType(2);
        settingData2.setMergeExtra(true);
        settingData2.setMergeExtraColumns(List.of("field1", "field2", "field3"));
        settingData2.setJoinExtraColumns(List.of("field4", "field5"));
        settingData2.setSumExtraColumns(List.of("field5"));
        extraVoucherSettingData.add(settingData2);


        Map<String, Object> typeMap = getHead(fieldInfoMap);
        /*Map<String, Map<String, Map<String, Object>>> rowListMap = getRowList(fieldInfoMap);
        mergeRow(rowListMap, extraVoucherSettingData);
        typeMap.put("2", rowListMap);*/

        System.out.println(JSONUtil.toJsonStr(typeMap));
    }

    /**
     * 获取字段值
     *
     * @param bussDataBase 业务数据
     * @return Map
     * {
     * "createTime_0" = "",
     * "deliveryTime_0" = "",
     * "payeeNo_1" = "",
     * "header_1" = ""
     * }
     */
    private Pair<Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo>, Map<String, Object>> getFieldInfoMap(BussDataBase bussDataBase, Long templateId) {
        // 解析业务数据为Map
        BussDataDetail bussDataDetail = bussDataBase.getBussDataDetail();
        Map<String, Object> flatBussData = bussDataBaseService.covertToMap(bussDataDetail.getContent());

        VoucherTemplateContent voucherTemplateContent = voucherTemplateContentService.selectById(templateId);
        VoucherTemplateContentInfo voucherTemplateContentInfo = JSONUtil.toBean(voucherTemplateContent.getContent(), VoucherTemplateContentInfo.class);

        // 凭证抬头字段列表重新设置fieldId = fieldId$1
        List<VoucherTemplateContentInfo.VoucherTemplateFieldInfo> headerFieldList = voucherTemplateContentInfo.getVoucherHeaderData();
        if (!CollectionUtils.isEmpty(headerFieldList)) {
            headerFieldList.forEach(voucherTemplateFieldInfo -> voucherTemplateFieldInfo.setFieldId(this.buildHeadFieldKey(voucherTemplateFieldInfo.getFieldId())));
        }

        // 分录区字段重新设置fieldId = fieldId$2$借方/贷方$序号
        List<VoucherTemplateContentInfo.VoucherTemplateTableFieldInfo> extraTableData = voucherTemplateContentInfo.getExtraTableData();
        if (!CollectionUtils.isEmpty(extraTableData)) {
            extraTableData.forEach(voucherTemplateTableFieldInfo -> {
                List<VoucherTemplateContentInfo.TableData> tableData = voucherTemplateTableFieldInfo.getTableData();
                List<VoucherTemplateContentInfo.VoucherTemplateFieldInfo> tableFieldList = voucherTemplateTableFieldInfo.getColumns();
                tableData.forEach(item -> {
                    tableFieldList.forEach(voucherTemplateFieldInfo -> {
                        VoucherTemplateContentInfo.VoucherTemplateFieldInfo v = new VoucherTemplateContentInfo.VoucherTemplateFieldInfo();
                        BeanUtils.copyProperties(voucherTemplateFieldInfo, v);
                        v.setFieldId(this.buildDetailFieldKey(voucherTemplateFieldInfo.getFieldId(), voucherTemplateTableFieldInfo.getType(), item.getItemIndex()));
                        headerFieldList.add(v);
                    });
                });
            });
        }

        // 按fieldId转换为map
        Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap = headerFieldList
                .stream()
                .collect(Collectors.toMap(VoucherTemplateContentInfo.VoucherTemplateFieldInfo::getFieldId, Function.identity()));

        // 将模板字段放入业务数据中方便条件取值计算
        fieldInfoMap.forEach((key, value) -> flatBussData.put(key, null));
        // 2.执行凭证字段规则
        this.handleFieldRule(voucherTemplateContent.getVoucherFieldRuleList(), flatBussData, fieldInfoMap, bussDataDetail);
        // 3.执行凭证通用规则
        this.handleCommonRule(voucherTemplateContent.getVoucherCommonRuleList(), flatBussData, fieldInfoMap);
        List<VoucherTemplateContentInfo.SettingData> extraVoucherSettingData = voucherTemplateContentInfo.getExtraVoucherSettingData();


        Map<String, Object> typeMap = getHead(fieldInfoMap);
        Map<String, Map<String, Map<String, Object>>> rowListMap = getRowList(fieldInfoMap);
        try {
            mergeRow(rowListMap, extraVoucherSettingData);
        } catch (Exception e) {
            log.error("凭证数据合并行异常", e);
            throw new ServiceException("凭证数据合并行异常:" + e.getMessage());
        }
        typeMap.put(CommonConstants.VOUCHER_ITEM, rowListMap);
        AtomicInteger count = new AtomicInteger();
        rowListMap.forEach((line, map) -> {
            map.forEach((pos, fieldMap) -> {
                //给凭证分录序号赋值
                count.getAndIncrement();
                fieldMap.put(BussDataFieldConstants.ITEM_NO_FIELD_ID, count.get());

                fieldMap.forEach((field, value) -> {
                    flatBussData.put(field + CommonConstants.DOLLAR + CommonConstants.VOUCHER_ITEM, value);
                });
                voucherTemplateContent.getVoucherCommonRuleList().forEach(voucherCommonRule -> {
                    MvelUtils.execute(voucherCommonRule.getRuleExp(), flatBussData);
                });
                fieldMap.keySet().forEach(field -> {
                    fieldMap.put(field, flatBussData.get(field + CommonConstants.DOLLAR + CommonConstants.VOUCHER_ITEM));
                });

                voucherTemplateContent.getVoucherFieldRuleList().forEach(voucherTemplateFieldRule -> {
                    String fieldId = voucherTemplateFieldRule.getFieldId().split("\\$")[0];
                    Object value = fieldMap.get(fieldId);
                    boolean isNull = Objects.isNull(value);
                    if (value instanceof List list) {
                        isNull = CollectionUtils.isEmpty(list);
                    } else if (value instanceof String str) {
                        isNull = StringUtils.isBlank(str);
                    }
                    if (isNull && voucherTemplateFieldRule.getRuleType() == 2) {
                        Object o = MvelUtils.execute(voucherTemplateFieldRule.getRuleExp(), flatBussData);
                        if (Objects.nonNull(o)) {

                            fieldMap.put(fieldId, o);
                        }
                    }
                });
            });
        });
        return new Pair<>(fieldInfoMap, typeMap);

    }

    /**
     * 合并行
     *
     * @param rowListMap              借方贷方数据
     * @param extraVoucherSettingData 合并规则
     */
    private static void mergeRow(Map<String, Map<String, Map<String, Object>>> rowListMap, List<VoucherTemplateContentInfo.SettingData> extraVoucherSettingData) {
        extraVoucherSettingData.forEach(settingData -> {
            Map<String, Map<String, Object>> lineMap = rowListMap.get(settingData.getType().toString());
            // 如果开启合并
            if (settingData.isMergeExtra()) {
                // 合计字段
                List<String> mergeExtraColumns = settingData.getMergeExtraColumns();
                // 合并字段
                List<String> joinExtraColumns = settingData.getJoinExtraColumns();
                // 求和字段
                List<String> sumExtraColumns = settingData.getSumExtraColumns();

                // 找出value相同的key集合做合并，value为行号集合
                Map<String, List<String>> keyMap = new HashMap<>();
                lineMap.forEach((line, rowMap) -> {
                    StringJoiner joiner = new StringJoiner(CommonConstants.COMMA);
                    if (!CollectionUtils.isEmpty(mergeExtraColumns)) {
                        mergeExtraColumns.forEach(fieldId -> {
                            List<Object> fieldValues = getFieldValuesByPrefix(rowMap, fieldId);
                            String fieldValue = CollectionUtils.isEmpty(fieldValues) || fieldValues.getFirst() == null ? "" : fieldValues.getFirst().toString();
                            joiner.add(fieldValue);
                        });
                    }
                    String combinationKey = joiner.toString();
                    keyMap.computeIfAbsent(combinationKey, k -> new ArrayList<>()).add(line);

                });

                Map<Pair<String, List<String>>, String> joinMap = new HashMap<>();
                Map<Pair<String, List<String>>, String> sumMap = new HashMap<>();
                // 在执行删除重复行之前，统一按 keyMap 将被合并行的 sourceItemId 汇总到第一行（逗号分隔），
                // 确保不管 joinExtraColumns / sumExtraColumns / 兰底逻辑 哪个路径执行删除，回写凭证行项目号时都能覆盖所有原始行
                keyMap.forEach((combinationKey, lines) -> {
                    if (lines.size() > 1) {
                        Map<String, Object> firstRowMap = lineMap.get(lines.getFirst());
                        StringJoiner sourceItemIdJoiner = new StringJoiner(CommonConstants.COMMA);
                        lines.forEach(line -> {
                            Map<String, Object> rowMap = lineMap.get(line);
                            List<Object> vals = getFieldValuesByPrefix(rowMap,
                                    BussDataFieldConstants.EXPENSE_POSITION + CommonConstants.DOLLAR
                                            + "sourceItemId");
                            String val = CollectionUtils.isEmpty(vals) || vals.getFirst() == null
                                    ? "" : vals.getFirst().toString();
                            if (StringUtils.isNotBlank(val)) {
                                sourceItemIdJoiner.add(val);
                            }
                        });
                        String mergedSourceItemIds = sourceItemIdJoiner.toString();
                        if (StringUtils.isNotBlank(mergedSourceItemIds)) {
                            firstRowMap.forEach((fieldId, fieldValue) -> {
                                if (fieldId.startsWith(BussDataFieldConstants.EXPENSE_POSITION
                                        + CommonConstants.DOLLAR + "sourceItemId")) {
                                    firstRowMap.put(fieldId, mergedSourceItemIds);
                                }
                            });
                        }
                    }
                });
                if (!CollectionUtils.isEmpty(joinExtraColumns)) {
                    joinExtraColumns.forEach(fieldId -> {
                        keyMap.forEach((key, lines) -> {
                            StringJoiner joiner = new StringJoiner(CommonConstants.COMMA);
                            lines.forEach(line -> {
                                Map<String, Object> rowMap = lineMap.get(line);
                                List<Object> fieldValues = getFieldValuesByPrefix(rowMap, fieldId);
                                String fieldValue = CollectionUtils.isEmpty(fieldValues) || fieldValues.getFirst() == null ? "" : fieldValues.getFirst().toString();
                                joiner.add(fieldValue);
                            });
                            joinMap.put(new Pair<>(fieldId, lines), joiner.toString());
                        });
                    });
                }

                if (!CollectionUtils.isEmpty(sumExtraColumns)) {
                    sumExtraColumns.forEach(fieldId -> {
                        keyMap.forEach((key, lines) -> {
                            List<String> values = new ArrayList<>();
                            lines.forEach(line -> {
                                Map<String, Object> rowMap = lineMap.get(line);
                                List<Object> fieldValues = getFieldValuesByPrefix(rowMap, fieldId);
                                String fieldValue = CollectionUtils.isEmpty(fieldValues) || fieldValues.getFirst() == null ? "" : fieldValues.getFirst().toString();
                                values.add(fieldValue);
                            });
                            sumMap.put(new Pair<>(fieldId, lines), values.stream().filter(StringUtils::isNotBlank).map(BigDecimal::new).reduce(BigDecimal::add).orElse(BigDecimal.ZERO).toString());
                        });
                    });
                }
                joinMap.forEach((key, value) -> {
                    Map<String, Object> rowMap = lineMap.get(key.getValue().getFirst());

                    rowMap.forEach((fieldId, fieldValue) -> {
                        if (fieldId.startsWith(key.getKey())) {
                            rowMap.put(fieldId, value);
                        }
                    });
                    for (int i = 1; i < key.getValue().size(); i++) {
                        lineMap.remove(key.getValue().get(i));
                    }
                });
                sumMap.forEach((key, value) -> {
                    Map<String, Object> rowMap = lineMap.get(key.getValue().getFirst());
                    rowMap.forEach((fieldId, fieldValue) -> {
                        if (fieldId.startsWith(key.getKey())) {
                            rowMap.put(fieldId, value);
                        }
                    });
                    for (int i = 1; i < key.getValue().size(); i++) {
                        lineMap.remove(key.getValue().get(i));
                    }
                });
                // 当 joinExtraColumns 和 sumExtraColumns 均未配置时，仍需根据 mergeExtraColumns 分组删除重复行
                // 否则相同汇总字段值的行不会被合并，导致生成多个分录
                // （sourceItemId 的汇总已在前置步骤统一处理）
                if (CollectionUtils.isEmpty(joinExtraColumns) && CollectionUtils.isEmpty(sumExtraColumns)) {
                    keyMap.forEach((combinationKey, lines) -> {
                        for (int i = 1; i < lines.size(); i++) {
                            lineMap.remove(lines.get(i));
                        }
                    });
                }
            }
            rowListMap.forEach((type, rowMap) -> {
                rowMap.forEach((line, map) -> {
                    // 创建一个列表来存储需要添加的项
                    Map<String, Object> newEntries = new HashMap<>();
                    // 创建一个列表来存储需要移除的键
                    List<String> keysToRemove = new ArrayList<>();
                    map.forEach((fieldId, fieldValue) -> {
                        if (fieldId.contains(CommonConstants.DOLLAR)) {
                            String newFieldId = fieldId.substring(0, fieldId.indexOf(CommonConstants.DOLLAR));
                            newEntries.put(newFieldId, fieldValue);
                            keysToRemove.add(fieldId);
                        }
                    });
                    // 执行修改操作
                    keysToRemove.forEach(map::remove);
                    map.putAll(newEntries);
                });
            });
        });
    }

    /**
     * 获取以指定前缀开头的字段值列表
     *
     * @param fieldInfoMap 字段信息Map
     * @param prefix       前缀
     * @return 匹配的字段值列表
     */
    public static List<Object> getFieldValuesByPrefix(Map<String, Object> fieldInfoMap, String prefix) {
        return fieldInfoMap.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(prefix))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }

    /**
     * 处理凭证通用规则
     *
     * @param voucherCommonRuleList 通用规则列表
     * @param bussData              业务数据
     * @param fieldInfoMap          字段信息
     */
    private void handleCommonRule(List<VoucherCommonRule> voucherCommonRuleList, Map<String, Object> bussData, Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap) {
        if (CollectionUtils.isEmpty(voucherCommonRuleList)) {
            return;
        }
        ICalculateFieldValueService calculateFieldValueService = calculateFieldValueServiceFactory.getService(2);
        voucherCommonRuleList.forEach(voucherCommonRule -> calculateFieldValueService.calculate(bussData, null, voucherCommonRule.getRuleExp()));

        fieldInfoMap.forEach((key, voucherTemplateFieldInfo) -> {
            Object value = bussData.get(key);
            if (Objects.nonNull(value)) {
                voucherTemplateFieldInfo.setFieldValue(value);
            }
        });
    }

    /**
     * 处理凭证字段规则
     *
     * @param voucherFieldRuleList 字段规则列表
     * @param bussData             业务数据
     * @param fieldInfoMap         字段信息
     */
    private void handleFieldRule(List<VoucherFieldRule> voucherFieldRuleList, Map<String, Object> bussData, Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> fieldInfoMap, BussDataDetail bussDataDetail) {
        if (CollectionUtils.isEmpty(voucherFieldRuleList)) {
            return;
        }
        Map<String, Object> detail = JSONUtil.toBean(bussDataDetail.getContent(), Map.class);
        bussData.put(BussDataFieldConstants.DETAIL_FIELD_ID, detail);
        voucherFieldRuleList.forEach(voucherFieldRule -> {
            ICalculateFieldValueService calculateFieldValueService = calculateFieldValueServiceFactory.getService(voucherFieldRule.getRuleType());
            String rule;
            if (voucherFieldRule.getRuleType() == 2) {
                List<Condition> conditions = JSONUtil.toList(voucherFieldRule.getRule(), Condition.class);
                List<Condition.ConditionItem> items = new ArrayList<>();
                conditions.forEach(condition -> {
                    List<Condition.ConditionItem> itemList = condition.getConditions();
                    itemList = itemList.stream().filter(item -> item.getType().equals(ConditionItemTypeEnum.FIELD.getCode())).toList();
                    items.addAll(itemList);
                });
                if (!CollectionUtils.isEmpty(items)) {
                    bussData.put("relFieldId", items.getFirst().getCode());
                }
                rule = voucherFieldRule.getRuleExp();
            } else {
                rule = JSONUtil.toBean(voucherFieldRule.getRule(), RuleInfo.class).getContent();
            }
            String fieldKey = voucherFieldRule.getFieldId();
            Object value = calculateFieldValueService.calculate(bussData, fieldKey, rule);
            fieldInfoMap.get(fieldKey).setFieldValue(value);
        });
    }

    /**
     * 构建模板头字段key
     *
     * @param fieldId 字段id
     * @return key
     */
    private String buildHeadFieldKey(String fieldId) {
        return fieldId + CommonConstants.DOLLAR + 1;
    }

    /**
     * 构建模板分录字段key
     *
     * @param fieldId 字段id
     * @return key
     */
    private String buildDetailFieldKey(String fieldId, Integer type, Integer pos) {
        return fieldId + CommonConstants.DOLLAR + 2 + CommonConstants.DOLLAR + type + CommonConstants.DOLLAR + pos;
    }

    /**
     * 分录区数据转换为sap明细行
     *
     * @param itemDataList 分录区数据
     * @param i            序号
     * @return PushSapDataDto.ItItem
     */
    private PushSapDataDto.ItItem getItItem(List<VoucherTemplateContentInfo.VoucherTemplateFieldInfo> itemDataList, int i) {
        PushSapDataDto.ItItem itItem = new PushSapDataDto.ItItem();
        itemDataList.forEach(voucherTemplateFieldInfo -> {
            Field field = ReflectionUtils.findField(PushSapDataDto.ItItem.class, voucherTemplateFieldInfo.getSapFieldId());
            if (Objects.nonNull(field)) {
                List<String> fieldValueList = (List<String>) voucherTemplateFieldInfo.getFieldValue();
                ReflectionUtils.makeAccessible(field);
                ReflectionUtils.setField(field, itItem, fieldValueList.get(i));
            }
        });
        return itItem;
    }

    /**
     * 结果校验
     *
     * @param fieldInfo 字段信息
     */
    private void validResult(VoucherTemplateContentInfo.VoucherTemplateFieldInfo fieldInfo) {
        //如果是凭证分录字段就不校验了，因为是后台自动生成的
        if (fieldInfo.getFieldId().startsWith(BussDataFieldConstants.ITEM_NO_FIELD_ID + CommonConstants.DOLLAR)) {
            return;
        }
        if (fieldInfo.isRequired() && (Objects.isNull(fieldInfo.getFieldValue()) || StrUtil.isBlankIfStr(fieldInfo.getFieldValue()))) {
            if (Objects.isNull(fieldInfo.getFieldValue())) {
                throw new ServiceException("凭证数据缺少必填字段：" + fieldInfo.getFieldName());
            }
            if (StrUtil.isBlankIfStr(fieldInfo.getFieldValue())) {
                throw new ServiceException("凭证数据缺少必填字段：" + fieldInfo.getFieldName());
            }
            if (fieldInfo.getFieldValue() instanceof List list) {
                if (CollectionUtils.isEmpty(list)) {
                    throw new ServiceException("凭证数据缺少必填字段：" + fieldInfo.getFieldName());
                }
                boolean isEmpty = list.stream().anyMatch(StrUtil::isBlankIfStr);
                if (isEmpty) {
                    throw new ServiceException("凭证数据缺少必填字段：" + fieldInfo.getFieldName());
                }
            }
        }
    }
}
