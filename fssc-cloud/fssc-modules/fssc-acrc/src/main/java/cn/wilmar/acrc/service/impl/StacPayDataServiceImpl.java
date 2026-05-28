package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.rabbitmq.SyncPayData2OriginProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqSyncPayDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.service.impl
 * @className: StacPayDataServiceImpl
 * @description: 接收客户回款数据
 * @author: guofeng5
 * @createAt: 2024-01-31 20:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-31 20:03
 * @comments: 接收回款发票，回款账扣
 * @version: V1.0
 */
@Service
@Slf4j
public class StacPayDataServiceImpl implements IStacPayDataService {

    private final ISysCustDataLogService sysCustDataLogService;
    private final IStacFormAcctDiscountService zkService;
    private final IStacFormHkInvoiceService fpService;
    private final IAcrcMdmService acrcMdmService;
    private final HttpMuleService muleService;
    private final SyncPayData2OriginProducer syncPayData2OriginProducer;

    @Autowired
    public StacPayDataServiceImpl(ISysCustDataLogService sysCustDataLogService,
                                  IStacFormAcctDiscountService zkService,
                                  IStacFormHkInvoiceService fpService,
                                  IAcrcMdmService acrcMdmService,
                                  HttpMuleService muleService,
                                  SyncPayData2OriginProducer syncPayData2OriginProducer){
        this.sysCustDataLogService = sysCustDataLogService;
        this.zkService = zkService;
        this.fpService = fpService;
        this.acrcMdmService = acrcMdmService;
        this.muleService = muleService;
        this.syncPayData2OriginProducer = syncPayData2OriginProducer;
    }

    @Slave
    @Override
    public List<StacFormPayDetail> queryHkInvoice(String vkorg, String kunnr){
        List<StacFormHkInvoice> list = fpService.list(new LambdaQueryWrapper<StacFormHkInvoice>()
                .eq(StacFormHkInvoice::getGsdm, vkorg)
                .eq(StacFormHkInvoice::getSudf, kunnr)
                .eq(StacFormHkInvoice::getSapWrbtrvat, StacConstant.SAP_WRBTRVAT)
                .eq(StacFormHkInvoice::getDelPortal, StacConstant.COMM_RESULT_N));
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        List<StacFormPayDetail> hkList = new ArrayList<>();
        list.forEach(item->{
            //将回款发票数据转换成应收明细数据
            StacFormPayDetail payDetail = new StacFormPayDetail();
            payDetail.setDataSource(StacConstant.DATA_SOURCE_I);
            payDetail.setSlId(item.getId());
            payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
            payDetail.setInvoicenum(item.getFph());
            payDetail.setDjbh(item.getDjbh());
            hkList.add(payDetail);
        });
        return hkList;
    }

    @Slave
    @Override
    public List<StacFormPayDetail> queryAcctDiscount(String vkorg, String kunnr){
        List<StacFormAcctDiscount> list = zkService.list(new LambdaQueryWrapper<StacFormAcctDiscount>()
                .eq(StacFormAcctDiscount::getGsdm, vkorg)
                .eq(StacFormAcctDiscount::getSudf, kunnr)
                .eq(StacFormAcctDiscount::getSapWrbtrvat, StacConstant.SAP_WRBTRVAT)
                .eq(StacFormAcctDiscount::getDelPortal, StacConstant.COMM_RESULT_N));
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        List<StacFormPayDetail> zkList = new ArrayList<>();
        list.forEach(item->{
            //将回款发票数据转换成应收明细数据
            StacFormPayDetail payDetail = new StacFormPayDetail();
            payDetail.setDataSource(StacConstant.DATA_SOURCE_D);
            payDetail.setSlId(item.getId());
            payDetail.setDocAmount(item.getHsje());
            payDetail.setDjbh(item.getDjbh());
            zkList.add(payDetail);
        });
        return zkList;
    }


    @Override
    public int updateInvoiceBatch(List<StacFormHkInvoice> list) {
        if(CollUtil.isEmpty(list)){
            return 0;
        }
        return fpService.updateInvoiceBatch(list);
    }

    @Override
    public void updateHkDataSapWrbtrvat(List<StacFormPayDetail> payDetailList) {
        //当前操作为清账，且所有行项目清账成功时
        if (payDetailList.stream().anyMatch(item -> StacConstant.DATA_SOURCE_I.equals(item.getDataSource()))) {
            //包含回款发票，按回款发票表主键id，更新剩余金额
            fpService.update(new LambdaUpdateWrapper<StacFormHkInvoice>()
                    .set(StacFormHkInvoice::getSapWrbtrvat, BigDecimal.ZERO)
                    .in(StacFormHkInvoice::getId,
                            payDetailList.stream()
                                    .filter(item -> StacConstant.DATA_SOURCE_I.equals(item.getDataSource()))
                                    .map(StacFormPayDetail::getSlId).toList()));
        }
        if (payDetailList.stream().anyMatch(item -> StacConstant.DATA_SOURCE_D.equals(item.getDataSource()))) {
            //包含回款账扣，按回款账扣表主键id，更新剩余金额
            zkService.update(new LambdaUpdateWrapper<StacFormAcctDiscount>()
                    .set(StacFormAcctDiscount::getSapWrbtrvat, BigDecimal.ZERO)
                    .in(StacFormAcctDiscount::getId,
                            payDetailList.stream()
                                    .filter(item -> StacConstant.DATA_SOURCE_D.equals(item.getDataSource()))
                                    .map(StacFormPayDetail::getSlId).toList()));
        }
    }

    @Override
    public EsbReturnMsg receivePayCustData(StacPayDataForm payDataForm) throws Exception {
        EsbReturnMsg esbReturnMsg = new EsbReturnMsg();
        ResponseResult result = new ResponseResult();
        result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
        result.setResponseDesc(StacConstant.SAVE_SUCCESS);
        List<ErrorInfo> errorInfoList = new ArrayList<>();
        try {
            if(ObjectUtil.isEmpty(payDataForm)){
                //数据为空时，直接返回错误消息
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                result.setResponseDesc("接收到的客户对账数据为空!");
                esbReturnMsg.setRspRslt(result);
                return esbReturnMsg;
            }
            //ESB传输唯一标记不能为空
            String transId = payDataForm.getTransId();
            if (StringUtils.isEmpty(transId)) {
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                String error = "传输批次号TransId为空";
                result.setResponseDesc(error);
                esbReturnMsg.setRspRslt(result);
                return esbReturnMsg;
            }
            String fpCspch = payDataForm.getFpCspch();
            String zkCspch = payDataForm.getZkCspch();
            if (StringUtils.isEmpty(fpCspch) || StringUtils.isEmpty(zkCspch)) {
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                String error = "回款发票传输批次号或回款账扣传输批次号为空";
                result.setResponseDesc(error);
                esbReturnMsg.setRspRslt(result);
                return esbReturnMsg;
            }
            //首先判断抬头信息数量和行项目数量
            //回款账扣行项目数
            int zkNum = NumberUtil.nullToZero(payDataForm.getZkNum());
            //回款发票行项目数
            int fpNum = NumberUtil.nullToZero(payDataForm.getFpNum());
            List<StacFormHkInvoice> fpList = payDataForm.getFpList();
            List<StacFormAcctDiscount> zkList = payDataForm.getZkList();
            int zkListNum = CollUtil.size(zkList);
            int fpListNum = CollUtil.size(fpList);
            if(zkNum!=zkListNum || fpNum != fpListNum){
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                result.setResponseDesc("抬头中数量和行项目数量不一致!");
                esbReturnMsg = responseMsg(payDataForm, result, errorInfoList);
                return esbReturnMsg;
            }
            Timestamp createTime = payDataForm.getCreateTime();

            String sourceSysId = payDataForm.getSourceSysId();
            //验证关键字段不能为空
            if(CollUtil.isNotEmpty(fpList)){
                //验证回款发票
                String logPrex = "回款发票，传输批次号：" + fpCspch;
                fpList.forEach(bean->{
                    bean.setCspch(fpCspch);
                    bean.setSourceSysId(sourceSysId);
                    bean.setCreatetime(createTime);
                    // 校验数据
                    String validStr = validFpData(bean, logPrex);
                    if (StringUtils.isNotEmpty(validStr)) {
                        ErrorInfo errorInfo = new ErrorInfo();
                        errorInfo.setUuid(bean.getUuid());
                        errorInfo.setInfo(validStr);
                        errorInfo.setDataType(StacConstant.PAY_DATA_TBTYPE_FP);
                        errorInfoList.add(errorInfo);
                    }
                });
            }
            if(CollUtil.isNotEmpty(zkList)){
                //验证回款账扣
                String logPrex = "回款账扣，传输批次号：" + fpCspch;
                zkList.forEach(bean->{
                    bean.setCspch(zkCspch);
                    bean.setSourceSysId(sourceSysId);
                    bean.setCreatetime(createTime);
                    String validStr = validZkData(bean, logPrex);
                    if (StringUtils.isNotEmpty(validStr)) {
                        ErrorInfo errorInfo = new ErrorInfo();
                        errorInfo.setUuid(bean.getUuid());
                        errorInfo.setInfo(validStr);
                        errorInfo.setDataType(StacConstant.PAY_DATA_TBTYPE_FP);
                        errorInfoList.add(errorInfo);
                    }
                });
            }
            if (!errorInfoList.isEmpty()) {
                //包含报错消息，验证不通过返回
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                result.setResponseDesc("字段校验未通过：");
                esbReturnMsg = responseMsg(payDataForm, result, errorInfoList);
                return esbReturnMsg;
            }
            EsbReturnMsg rs = saveStacPayData(payDataForm);
            esbReturnMsg = responseMsg(payDataForm, rs.getRspRslt(), rs.getError_info());
        } catch (Exception e) {
            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            result.setResponseDesc("客户对账数据接收异常!");
            esbReturnMsg.setRspRslt(result);
            log.error("接收客户回款数据执行receivePayCustData方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        return esbReturnMsg;
    }

    @Override
    public EsbReturnMsg syncPayCustData2Origin(StacPayDataForm payDataForm) throws Exception {
        EsbReturnMsg returnMsg = new EsbReturnMsg();
        ResponseResult rsp = new ResponseResult();
        rsp.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
        returnMsg.setRspRslt(rsp);
        if(ObjectUtil.isNotEmpty(payDataForm)){
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.CCP2_FI_PAY_DATA_URL);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, payDataForm.getSourceSysId());
            headers.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
            headers.put(MuleHeaderContants.TRANS_ID, payDataForm.getTransId());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(payDataForm);
            String rsMsg = muleService.doPost(uri, jsonStr, headers, "回款数据同步至2.0", InterfaceType.SYN_DATA_CCP2);
            if (StringUtils.isNotEmpty(rsMsg)) {
                returnMsg = JSONUtil.toBean(rsMsg, EsbReturnMsg.class);
            }
        }
        return returnMsg;
    }

    @Override
    public void sendCustDataToFssc2(StacPayDataForm payDataForm) {
        //数据接收后，需要同步数据至2.0
        RabbitmqMessageEntity<StacPayDataForm> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqSyncPayDataConfig.ROUTING_KEY);
        BatchFormUtils.handleHkInfo(payDataForm);
        messageEntity.setData(payDataForm);
        syncPayData2OriginProducer.sendSyncPayData(messageEntity);
    }

    /**
     * @MethodName: saveAcrcCustData
     * @Description: 保存回款发票、账扣数据
     * @Author: guof
     * @Date: 2023/12/27 21:29
     * @param: payDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    private EsbReturnMsg saveStacPayData(StacPayDataForm payDataForm) throws Exception {
        EsbReturnMsg msg = new EsbReturnMsg();
        ResponseResult response = new ResponseResult();
        List<ErrorInfo> errInfoList = new ArrayList<>();
        try {
            errInfoList.addAll(dealHp(payDataForm.getFpList()));
            errInfoList.addAll(dealZK(payDataForm.getZkList()));
            if (CollUtil.isEmpty(errInfoList)) {
                response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
                response.setResponseDesc("Success");
            } else {
                response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                response.setResponseDesc("TRANS_ID=" + payDataForm.getTransId() + "，客户回款数据存在保存失败的记录");
            }
        } catch (Exception e) {
            log.error("接收客户回款数据执行saveStacPayData方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        msg.setRspRslt(response);
        msg.setError_info(errInfoList);
        return msg;
    }

    /**
     * @Description:
     * @param: zkList 账扣信息
     * @return:
     */
    public List<ErrorInfo> dealZK(List<StacFormAcctDiscount> zkList)throws Exception{
        List<ErrorInfo> errInfoList = new ArrayList<>();
        if(CollUtil.isNotEmpty(zkList)){
            Timestamp createTime = new Timestamp(System.currentTimeMillis());
            zkList.forEach(bean->{
                //数据处理转换：销售组织转大写，售达方、送达方补充前导0至10位
                bean.setGsdm(StringUtils.upperCase(bean.getGsdm()));
                bean.setSudf(convertCustomer(bean.getSudf()));
                bean.setSodf(convertCustomer(bean.getSodf()));
                bean.setCreatetime(createTime);
            });
            List<StacFormAcctDiscount> updateList = zkList.stream().filter(bean->StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getGxbj())
                    || StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getDele())).toList();
            List<StacFormAcctDiscount> addList = zkList.stream().filter(bean->!StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getGxbj())
                    && !StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getDele())).toList();
            try {
                boolean rslt = true;
                if(CollUtil.isNotEmpty(updateList)){
                    //按UUID更新
                    zkService.updateBatch(updateList);
                }
                if(CollUtil.isNotEmpty(addList)){
                    //保存数据
                    rslt = zkService.saveBatch(addList);
                }
                if(!rslt){
                    ErrorInfo errinfo = new ErrorInfo();
                    errinfo.setInfo("保存账扣信息信息失败；");
                    errinfo.setDataType(StacConstant.PAY_DATA_TBTYPE_ZK);
                    errInfoList.add(errinfo);
                }

            } catch (Exception e) {
                ErrorInfo errinfo = new ErrorInfo();
                errinfo.setInfo(StringUtils.substring(e.getMessage(), 0, 200));
                errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
                errInfoList.add(errinfo);
                log.error("接收客户对账数据执行dealSettlementData方法时异常，异常信息：{}", e.toString());
                throw e;
            }
        }
        return errInfoList;
    }

    /**
     * @Description:
     * @param fpList 发票信息
     * @return:
     */
    public List<ErrorInfo> dealHp(List<StacFormHkInvoice> fpList)throws Exception{
        List<ErrorInfo> errInfoList = new ArrayList<>();
        if(CollUtil.isNotEmpty(fpList)){
            Timestamp createTime = new Timestamp(System.currentTimeMillis());
            fpList.forEach(bean->{
                String sudf = bean.getSudf();
                String sodf = bean.getSodf();
                //数据处理转换：销售组织转大写，售达方、送达方补充前导0至10位
                bean.setGsdm(StringUtils.upperCase(bean.getGsdm()));
                bean.setSudf(convertCustomer(sudf));
                bean.setSodf(convertCustomer(sodf));
                bean.setCreatetime(createTime);
            });
            List<StacFormHkInvoice> updateList = fpList.stream().filter(bean->StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getGxbj()) ||StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getDele())).toList();
            List<StacFormHkInvoice> addList = fpList.stream().filter(bean->!StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getGxbj()) && !StacConstant.COMM_RESULT_Y.equalsIgnoreCase(bean.getDele())).toList();

            try {
                boolean rslt = true;
                if(CollUtil.isNotEmpty(updateList)){
                    //按UUID更新
                    fpService.updateBatch(updateList);
                }
                if(CollUtil.isNotEmpty(addList)){
                    rslt = fpService.saveBatch(addList);
                }
                if(!rslt){
                    ErrorInfo errinfo = new ErrorInfo();
                    errinfo.setInfo("保存账扣信息信息失败；");
                    errinfo.setDataType(StacConstant.PAY_DATA_TBTYPE_ZK);
                    errInfoList.add(errinfo);
                }

            } catch (Exception e) {
                String message = e.getMessage();
                if (message != null && message.length() > 200) {
                    message = message.substring(0, 200);
                }
                ErrorInfo errinfo = new ErrorInfo();
                errinfo.setInfo(message);
                errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
                errInfoList.add(errinfo);
                log.error("接收客户对账数据执行dealSettlementData方法时异常，异常信息：{}", e.toString());
                throw e;
            }
        }
        return errInfoList;
    }

    /**
     * 验证回款发票数据
     * @param: bean
     * @param: logPrex
     * @return:
     */
    private String validFpData(StacFormHkInvoice bean, String logPrex){
        StringBuilder tempBuff = new StringBuilder();
        boolean isValid = true;

        String gsdm = bean.getGsdm();// 销售组织
        String sudf = bean.getSudf();// 售达方
        String uuid = bean.getUuid();// UUID
        String scbj = bean.getScbj();// 上传标识
        String fph = bean.getFph();// 发票号IT_HKZK

        if(StringUtils.isEmpty(gsdm)){
            isValid = false;
            tempBuff.append("GSDM销售组织为空；");
        }
        if(StringUtils.isEmpty(sudf)){
            isValid = false;
            tempBuff.append("SUDF售达方为空；");
        }
        if(StringUtils.isEmpty(uuid)){
            isValid = false;
            tempBuff.append("UUID为空；");
        }
        if(StringUtils.isEmpty(scbj)){
            isValid = false;
            tempBuff.append("SCBJ上传标识为空；");
        }

        if(Validator.hasChinese(gsdm)){
            isValid = false;
            tempBuff.append("销售组织包含中文；");
        }else if(validLength(gsdm, 4)){
            isValid = false;
            tempBuff.append("销售组织长度最大为4；");
        }

        if(Validator.hasChinese(sudf)){
            isValid = false;
            tempBuff.append("售达方包含中文；");
        }else if(validLength(sudf, 10)){
            isValid = false;
            tempBuff.append("售达方长度最大为10；");
        }

        if(Validator.hasChinese(fph)){
            isValid = false;
            tempBuff.append("发票号包含中文；");
        } else if(validLength(fph, 20)){
            isValid = false;
            //发票号包全电发票，最大为20位
            tempBuff.append("发票号长度最大为20；");
        }
        String temp = logPrex + "，UUID=" + uuid + "的记录:";
        String errMsg = tempBuff.toString();
        if(isValid){
            return errMsg;
        } else {
            return temp + errMsg;
        }
    }

    /**
     * 校验回款账扣
     * @param: bean
     * @param: logPrex
     * @return:
     */
    private String validZkData(StacFormAcctDiscount bean, String logPrex){
        StringBuilder tempBuff = new StringBuilder();
        boolean isValid = true;

        String gsdm = bean.getGsdm();// 销售组织
        String sudf = bean.getSudf();// 售达方
        String uuid = bean.getUuid();// UUID
        String scbj = bean.getScbj();// 上传标识

        if(StringUtils.isEmpty(gsdm)){
            isValid = false;
            tempBuff.append("GSDM销售组织为空；");
        }
        if(StringUtils.isEmpty(sudf)){
            isValid = false;
            tempBuff.append("SUDF售达方为空；");
        }
        if(StringUtils.isEmpty(uuid)){
            isValid = false;
            tempBuff.append("UUID为空；");
        }
        if(StringUtils.isEmpty(scbj)){
            isValid = false;
            tempBuff.append("SCBJ上传标识为空；");
        }

        if(Validator.hasChinese(gsdm)){
            isValid = false;
            tempBuff.append("销售组织包含中文；");
        }else if(validLength(gsdm, 4)){
            isValid = false;
            tempBuff.append("销售组织长度最大为4；");
        }

        if(Validator.hasChinese(sudf)){
            isValid = false;
            tempBuff.append("售达方包含中文；");
        }else if(validLength(sudf, 10)){
            isValid = false;
            tempBuff.append("售达方长度最大为10；");
        }
        String temp = logPrex + "，UUID=" + uuid + "的记录:";
        String errMsg = tempBuff.toString();
        if(isValid){
            return errMsg;
        } else {
            return temp + errMsg;
        }
    }

    /**
     * @MethodName: responseMsg
     * @Description: 封装返回信息
     * @Author: guof
     * @Date: 2024年1月31日22:00:37
     * @param: payDataForm
     * @param: result
     * @param: errList
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    private EsbReturnMsg responseMsg(StacPayDataForm payDataForm, ResponseResult result, List<ErrorInfo> errList) throws Exception {
        EsbReturnMsg esbMsg = new EsbReturnMsg();
        try {
            if (CollUtil.isNotEmpty(errList)) {
                String responseDesc = result.getResponseDesc();
                StringBuilder errBuff = new StringBuilder();
                errBuff.append(responseDesc);

                //循环处理errList，将数据库报错转换为可直接理解的提示消息
                errList.forEach(errorInfo -> {
                    String errorInfoMsg = errorInfo.getInfo();
                    errBuff.append("UUID=")
                            .append(errorInfo.getUuid())
                            .append("，DataType=")
                            .append(errorInfo.getDataType())
                            .append("，info=")
                            .append(errorInfoMsg)
                            .append("；");
                });

                result.setResponseDesc(errBuff.toString());
                esbMsg.setError_info(errList);
            }
            esbMsg.setRspRslt(result);
            //保存日志信息
            savePayDataLog(payDataForm, result);
        } catch (Exception e) {
            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            result.setResponseDesc(result.getResponseDesc() + "，返回responseMsg信息时异常" + e.getMessage());
            esbMsg.setRspRslt(result);
            log.error("接收客户对账数据执行responseMsg方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        return esbMsg;
    }

    /**
     * @MethodName: saveCustDataLog
     * @Description: 保存日志信息
     * @Author: guof
     * @Date: 2023/12/27 14:31
     * @param: payDataForm
     * @param: result
     * @return: boolean
     */
    private void savePayDataLog(StacPayDataForm payDataForm, ResponseResult result) throws Exception {
        String zresult = StacConstant.COMM_RESULT_S;
        try {
            String responseCode = result.getResponseCode();
            if (AcrcConstant.CUST_DATA_MSG_TYPE_FAILED.equals(responseCode)) {
                zresult = StacConstant.COMM_RESULT_E;
            }

            if (ObjectUtil.isNotEmpty(payDataForm)) {
                String transId = payDataForm.getTransId();
                Timestamp createTime = payDataForm.getCreateTime();
                Timestamp currTimeStamp = ObjectUtil.isEmpty(createTime) ? new Timestamp(System.currentTimeMillis()) : createTime;

                List<SysCustDataLog> logList = new ArrayList<>();

                String zkCspch = payDataForm.getZkCspch();
                String sourceSysId = payDataForm.getSourceSysId();

                if (StringUtils.isNotEmpty(zkCspch)) {
                    SysCustDataLog sLog = new SysCustDataLog();
                    sLog.setCspch(zkCspch);
                    sLog.setZnum(NumberUtil.nullToZero(payDataForm.getZkNum()));
                    sLog.setTransId(transId);
                    sLog.setZtype(StacConstant.PAY_DATA_TBTYPE_ZK);
                    sLog.setCreateTime(currTimeStamp);
                    sLog.setZresult(zresult);
                    sLog.setSourceSysId(sourceSysId);
                    logList.add(sLog);
                }
                String fpCspch = payDataForm.getFpCspch();
                if (StringUtils.isNotEmpty(fpCspch)) {
                    SysCustDataLog zLog = new SysCustDataLog();
                    zLog.setCspch(fpCspch);
                    zLog.setZnum(NumberUtil.nullToZero(payDataForm.getFpNum()));
                    zLog.setTransId(transId);
                    zLog.setZtype(StacConstant.PAY_DATA_TBTYPE_FP);
                    zLog.setCreateTime(currTimeStamp);
                    zLog.setZresult(zresult);
                    zLog.setSourceSysId(sourceSysId);
                    logList.add(zLog);
                }
                sysCustDataLogService.saveBatch(logList);
            }
        } catch (Exception e) {
            log.error("接收客户对账数据执行saveCustDataLog方法时异常，异常信息：{}", e.toString());
            throw e;
        }
    }

    /**
     * @MethodName: validLength
     * @Description: 校验字符串是否是指定长度
     * @Author: guof
     * @Date: 2023/12/27 17:56
     * @param: str
     * @param: length
     * @return: boolean
     */
    private boolean validLength(String str, int length) {
        return StringUtils.isNotEmpty(str) && (str.length() - length) > 0;
    }

    /**
     * 转换客户号
     * @param: customer
     * @return:
     */
    private String convertCustomer(String customer){
        if(StringUtils.isNotEmpty(customer)){
            return StrUtil.fillBefore(customer, '0', 10);
        }
        return customer;
    }
}