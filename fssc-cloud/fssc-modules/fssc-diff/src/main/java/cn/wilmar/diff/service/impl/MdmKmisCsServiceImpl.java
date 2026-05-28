package cn.wilmar.diff.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcNotifyAcctConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.diff.api.domain.MdmKmisCs;
import cn.wilmar.diff.constant.DictConstant;
import cn.wilmar.diff.constant.KmisConstant;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialHeadVo;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialItemVo;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialVo;
import cn.wilmar.diff.mapper.MdmKmisCsMapper;
import cn.wilmar.diff.rabbitmq.CustomerSerialProducer;
import cn.wilmar.diff.service.IMdmKmisCsService;
import cn.wilmar.diff.util.Ccp2Util;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_cs(kmis厂编主数据表)】的数据库操作Service实现
 * @createDate 2024-03-08 15:14:02
 */
@Slf4j
@Service
public class MdmKmisCsServiceImpl extends ServiceImpl<MdmKmisCsMapper, MdmKmisCs>
        implements IMdmKmisCsService {
    private final MdmKmisCsMapper csMapper;
    private final RedisService redisService;
    private final HttpMuleService httpMuleService;

    private final CustomerSerialProducer customerSerialProducer;

    @Autowired
    public MdmKmisCsServiceImpl(MdmKmisCsMapper csMapper,
                                RedisService redisService,
                                HttpMuleService httpMuleService,
                                CustomerSerialProducer customerSerialProducer) {
        this.csMapper = csMapper;
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
        this.customerSerialProducer = customerSerialProducer;
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void saveAndUpdateCsData(KmisCustomerSerialVo data, String transId) {
        // JSONUtil.toJsonStr() 方法默认不会包含值为 null 的属性，在此设置false，时间格式yyyy-MM-dd HH:mm:ss
        JSONConfig jsonConfig = new JSONConfig().setDateFormat(DatePattern.NORM_DATETIME_PATTERN);
        jsonConfig.setIgnoreNullValue(false);
        // 声明：无K系统单据号的行号清单
        List<String> invalidData = new ArrayList<>();
        // 声明：回写KMIS消息-JSON格式
        JSONObject toKims = new JSONObject();
        // 表头消息
        JSONArray aHeaders = new JSONArray();
        // 声明：回写KMIS消息-行项目集合
        JSONArray aItems = new JSONArray();
        // 数据校验
        // 检查和移除表头无效数据
        List<KmisCustomerSerialHeadVo> headers = data.getHeaders();
        Set<String> headBillIdList = new HashSet<>();
        // 无效表头数据计数器
        // 循环表头，以KMIS单据号为Key转换为Map
        // 获取当数据-数据合法化检查：都不能为空
        int headSize = headers.size();
        for (int i = headSize - 1; i >= 0; i--) {
            if (checkHeader(headers.get(i), aHeaders)) {
                headBillIdList.add(headers.get(i).getBillId());
            } else {
                headers.remove(i);
            }
        }
        // 校验行项目
        // 移除K系统单据号为空的行项目
        List<KmisCustomerSerialItemVo> items = data.getItems();
        // 无效行项目数据计数器
        for (int i = items.size() - 1; i >= 0; i--) {
            KmisCustomerSerialItemVo itemVo = items.get(i);
            if (StringUtils.isEmpty(itemVo.getBillId())) {
                invalidData.add("" + i);
                items.remove(i);
            }
        }
        if (CollUtil.isNotEmpty(invalidData)) {
            String[] tempArray = invalidData.toArray(new String[0]);
            aHeaders.add(setHeaderJsonObject("NULL", KmisConstant.MESSAGE_CODE_ERROR, "行项目序号(首行=0):" + Arrays.toString(tempArray) + "K系统单据号为空"));
        }
        // 检查行项目数据
        // 行项目数据按K系统单据号分组
        Map<String, List<KmisCustomerSerialItemVo>> itemMap = items.stream().collect(Collectors.groupingBy(KmisCustomerSerialItemVo::getBillId));
        for (Map.Entry<String, List<KmisCustomerSerialItemVo>> entry : itemMap.entrySet()) {
            List<KmisCustomerSerialItemVo> itemVoList = entry.getValue();
            // K系统单据号
            String billId = entry.getKey();
            handleItems(billId, itemVoList, aItems, headBillIdList, aHeaders);
        }
        List<KmisCustomerSerialItemVo> tempItems = new ArrayList<>();
        itemMap.values().forEach(tempItems::addAll);
        data.setItems(tempItems);
        // 数据转换
        List<MdmKmisCs> mdmKmisCsList = this.convertCsData(data);
        if (CollUtil.isNotEmpty(mdmKmisCsList) && csMapper.saveOrUpdateBatch(mdmKmisCsList) >= 0) {
            // 推送CCP2
            Ccp2Util.callCcp2Service(KmisConstant.DIFF_CCP2_URL_CS,
                    null,
                    JSONUtil.toJsonStr(data, jsonConfig));
        }

        // 回调KMIS接收情况
        toKims.set("systemId", KmisConstant.CCP_SYSTEM_ID);
        toKims.set("batchId", data.getBatchId());
        // 增加整单处理消息
        toKims.set("headers", aHeaders);
        // 增加-行项目消息集合
        if (CollUtil.isNotEmpty(aItems)) {
            toKims.set("items", aItems);
        }
        String jsonBody = toKims.toString();
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + DictConstant.URL_BACK_CS);
        if (StringUtils.isEmpty(url)) {
            log.error("获取回写厂编接收情况的地址{}失败：！", CacheConstants.SYS_CONFIG_KEY + DictConstant.URL_BACK_CS);
            return;
        }
        //请求头
        Map<String, String> header = new HashMap<>();
        // 设置头部信息
        String uuid = IdUtil.fastUUID();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        // 调用
        String result = httpMuleService.doPost(url, jsonBody, header, KmisConstant.KMIS_DATA_TYPE_CS, InterfaceType.KMIS_MDM);
        log.error("推送KMIS回写厂编返回消息trans_id：{}，返回内容：{} 推送消息：{}", uuid, result, jsonBody);
    }

    @Override
    public void receiveData(KmisCustomerSerialVo data) {
        RabbitmqMessageEntity<KmisCustomerSerialVo> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("接收KMIS厂编");
        messageEntity.setRoutingKey(RabbitmqAcrcNotifyAcctConfig.ROUTING_KEY_NOTIFY_ACCT);
        messageEntity.setData(data);
        customerSerialProducer.sendMessage(messageEntity);
    }

    private static void handleItems(String billId, List<KmisCustomerSerialItemVo> itemVoList, JSONArray aItems, Set<String> headBillIdList, JSONArray aHeaders) {
        int itemSize = itemVoList.size();
        // 整单检查是否成功
        boolean beHeadOk = true;
        boolean beItemOk;
        for (int i = itemSize - 1; i >= 0; i--) {
            KmisCustomerSerialItemVo itemVo = itemVoList.get(i);
            // K系统单据号-KMIS系统项目ID SNO 长度=10
            String number = itemVo.getNumber();
            beItemOk = checkCsitem(itemVo, billId, number, aItems);
            beHeadOk &= beItemOk;
            // 判断行项目的K系统单据号在表头合法MAP中不存在，则视为无效数据
            if (beItemOk && headBillIdList.contains(billId)) {
                aItems.add(setItemJsonObject(billId, number, KmisConstant.MESSAGE_CODE_SUCCESS, "行项目检查成功"));
            } else {
                itemVoList.remove(i);
                aItems.add(setItemJsonObject(billId, number, KmisConstant.MESSAGE_CODE_ERROR, "行项目的K系统单据号在表头中校验失败"));
            }
        }
        // 表头返还信息
        if (beHeadOk) {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_SUCCESS, "数据检查成功"));
        } else {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_ERROR, "数据检查失败"));
        }
    }

    private static boolean checkCsitem(KmisCustomerSerialItemVo itemVo, String billId, String number, JSONArray aItems) {
        boolean beItemOk = true;
        // **KMIS单据号-不能为空 长度=12
        beItemOk &= checkItemRequestStrField(billId, 12, billId, number, "KMIS单据号检查失败：长度大于20", aItems);
        // 必填项检查
        // 产品组 SPART 长度=2
        beItemOk &= checkItemRequestStrField(itemVo.getDivision(), 2, billId, number, "产品组检查失败：为空或长度大于2", aItems);
        // 售达方 KUNNR 长度=10
        beItemOk &= checkItemRequestStrField(itemVo.getSoldToParty(), 10, billId, number, "售达方检查失败：为空或长度大于10", aItems);
        // KMIS厂商编码 CSID 长度=10
        beItemOk &= checkItemRequestStrField(itemVo.getKmisCustomerCode(), 10, billId, number, "KMIS厂商编码检查失败：为空或长度大于10", aItems);
        // 厂商编码类型 CSTYPE 长度=2
        beItemOk &= checkItemRequestStrField(itemVo.getCustomerCodeType(), 2, billId, number, "厂商编码类型检查失败：为空或长度大于2", aItems);
        // 厂商编码 CSCODE 长度=20
        beItemOk &= checkItemRequestStrField(itemVo.getCustomerCode(), 20, billId, number, "厂商编码检查失败：为空或长度大于20", aItems);
        // 厂商编码描述 CSTEXT 长度=200
        beItemOk &= checkItemRequestStrField(itemVo.getCustomerCodeDes(), 200, billId, number, "厂商编码描述检查失败：为空或长度大于200", aItems);
        // 类型：01-新增客户厂编 02-调整客户厂编编码或启用被禁用的厂编编码 03-禁用厂编编码 ZTYPE 长度=2
        beItemOk &= checkItemRequestStrField(itemVo.getCodeStatus(), 2, billId, number, "操作类型检查失败：为空或长度大于2", aItems);

        // 以下参数，有则检查，无时不检查
        // KMIS系统项目ID SNO 长度=10
        beItemOk &= checkItemStrField(number, 10, billId, number, "KMIS系统项目ID检查失败：为空或长度大于10", aItems);
        // 创建人 CNAME 长度=12
        beItemOk &= checkItemStrField(itemVo.getCreateUser(), 12, billId, number, "创建人检查失败：长度大于12", aItems);
        // 创建日期 CDATE 长度=10
        beItemOk &= checkItemStrField(itemVo.getCreateDate(), 10, billId, number, "创建日期检查失败：长度大于10", aItems);
        // 创建时间 CTIMS 长度=8
        beItemOk &= checkItemStrField(itemVo.getCreateTime(), 10, billId, number, "创建时间检查失败：长度大于8", aItems);
        return beItemOk;
    }

    private static boolean checkItemRequestStrField(String value, int length, String billId, String number, String msgTxt, JSONArray aItems) {
        if (StringUtils.isEmpty(value) || value.length() > length) {
            aItems.add(setItemJsonObject(billId, number, KmisConstant.MESSAGE_CODE_ERROR, msgTxt));
            return false;
        }
        return true;
    }

    private static boolean checkItemStrField(String value, int length, String billId, String number, String msgTxt, JSONArray aItems) {
        if (StringUtils.isNotEmpty(value) && value.length() > length) {
            aItems.add(setItemJsonObject(billId, number, KmisConstant.MESSAGE_CODE_ERROR, msgTxt));
            return false;
        }
        return true;
    }

    private static boolean checkHeader(KmisCustomerSerialHeadVo headVo, JSONArray aHeaders) {
        boolean checked = true;
        // K系统单据号检查：12位字符
        String billId = headVo.getBillId();
        if (StringUtils.isEmpty(billId) || billId.length() > 20) {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_ERROR, "K系统单据号检查失败，为空或长度大于20位字符"));
            checked = false;
        }
        // 销售组织检查：4位字符
        if (StringUtils.isEmpty(headVo.getSalesOrganization()) || headVo.getSalesOrganization().length() > 4) {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_ERROR, "销售组织检查失败，为空或长度大于4位字符"));
            checked = false;
        }
        // 财年检查：4位数字型字符
        if (StringUtils.isEmpty(headVo.getYear()) || headVo.getYear().length() > 4) {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_ERROR, "财年检查失败，为空或长度大于4位字符"));
            checked = false;
        }
        // 分销渠道检查：2位字符
        if (StringUtils.isEmpty(headVo.getDistributionChannel()) || headVo.getDistributionChannel().length() > 2) {
            aHeaders.add(setHeaderJsonObject(billId, KmisConstant.MESSAGE_CODE_ERROR, "分销渠道检查失败，为空或长度大于2位字符"));
            checked = false;
        }
        return checked;
    }

    private static JSONObject setHeaderJsonObject(String billid, String status, String message) {
        JSONObject oHeader = new JSONObject();
        oHeader.set("billId", billid);
        oHeader.set("status", status);
        oHeader.set("message", message);
        return oHeader;
    }

    private static JSONObject setItemJsonObject(String billid, String number, String status, String message) {
        JSONObject oHeader = new JSONObject();
        oHeader.set("billId", billid);
        oHeader.set("number", number);
        oHeader.set("status", status);
        oHeader.set("message", message);
        return oHeader;
    }

    /**
     * @Description 转换为入库数据
     * @param data 接口传输原始数据
     * @return java.util.List<cn.wilmar.diff.api.domain.MdmKmisCs>
     * @Author xinpu
     * @Date 2024-03-12 13:25
     */
    private List<MdmKmisCs> convertCsData(KmisCustomerSerialVo data) {
        List<MdmKmisCs> output = new ArrayList<>();
        // 表头信息数据
        List<KmisCustomerSerialHeadVo> headers = data.getHeaders();
        // 行项目数据
        List<KmisCustomerSerialItemVo> items = data.getItems();
        // 声明：K系统单据号对应的表头信息
        Map<String, KmisCustomerSerialHeadVo> headerMap = headers.stream().collect(
                Collectors.toMap(KmisCustomerSerialHeadVo::getBillId, Function.identity(), (key1, key2) -> key2)
        );
        // 声明：行项目按BILLID进行分类汇总的MAP
        Map<String, List<KmisCustomerSerialItemVo>> itemMap = items.stream().collect(
                Collectors.groupingBy(KmisCustomerSerialItemVo::getBillId)
        );
        itemMap.forEach((k, v) -> {
            KmisCustomerSerialHeadVo headVo = headerMap.get(k);
            String vkorg = headVo.getSalesOrganization();
            String vtweg = headVo.getDistributionChannel();
            int gjahr = NumberUtil.parseInt(headVo.getYear());
            v.forEach(item -> {
                MdmKmisCs cs = new MdmKmisCs();
                cs.setBillid(k);// BILLID K系统单据号
                cs.setVkorg(vkorg);// VKORG 销售组织-表头数据
                cs.setVtweg(vtweg);// VTWEG 分销渠道-表头数据
                cs.setGjahr(gjahr);// GJAHR 财年-表头数据
                cs.setSpart(item.getDivision());// SPART 产品组
                cs.setKunnr(item.getSoldToParty());// KUNNR 售达方
                cs.setCsid(item.getKmisCustomerCode());// CSID 厂商编码代码
                cs.setCscode(item.getCustomerCode().toUpperCase());// CSCODE 厂商编码-转大写
                cs.setCstext(item.getCustomerCodeDes());// CSTEXT 厂商编码描述
                cs.setZtype(item.getCodeStatus());// 类型:01创建、02修改&清零、03禁用
                cs.setCname(item.getCreateUser());// CNAME 创建人
                cs.setCdate(item.getCreateDate());// CDATE 日期
                cs.setCtims(item.getCreateTime());// CTIMS 时间
                cs.setCstype(item.getCustomerCodeType());// CSTYPE 厂编类型
                cs.setSno(item.getNumber());// SNO K系统项目ID
                output.add(cs);
            });
        });
        return output;
    }
}




