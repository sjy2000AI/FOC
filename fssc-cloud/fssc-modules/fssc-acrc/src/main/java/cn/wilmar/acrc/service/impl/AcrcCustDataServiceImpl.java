package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcCustDataForm;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.ErrorInfo;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.ResponseResult;
import cn.wilmar.acrc.domain.SysCustDataLog;
import cn.wilmar.acrc.domain.dto.AcrcCustDataFormDTO;
import cn.wilmar.acrc.domain.dto.AcrcFormDiscountFeeDTO;
import cn.wilmar.acrc.domain.dto.CustDataTemplate;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.CustDataVO;
import cn.wilmar.acrc.domain.vo.SettlementDataVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.rabbitmq.SyncCustData2OriginProducer;
import cn.wilmar.acrc.service.IAcrcBatchBizLogicService;
import cn.wilmar.acrc.service.IAcrcCustDataService;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormDiscountFeeService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataDeleService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormSettlementDataService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ISysCustDataLogService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqSyncCustDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.MultiVauleFilterConstant;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.system.api.domain.SysUser;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcCustDataServiceImpl
 * @Description: 对账平台客户数据服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-28 20:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-28 20:56
 * @Comments: 对账平台客户数据服务实现
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcCustDataServiceImpl implements IAcrcCustDataService {

    // 提取键映射为静态常量（避免重复创建）
    private static final Map<String, String> KEY_MAPPING = Map.of(
            "salesOrg", "gsdm",
            "cust", "sudf",
            "bolNo", "sapTo",
            "docNo", "djbh",
            "mrtl", "wlh",
            "poNo", "cgddh"
    );
    private final ISysCustDataLogService sysCustDataLogService;
    private final IAcrcFormSettlementDataService acrcFormSettlementDataService;
    private final IAcrcFormDiscountFeeService acrcFormDiscountFeeService;
    private final IAcrcFormMarketDataService acrcFormMarketDataService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;
    private final HttpMuleService httpMuleService;
    private final SyncCustData2OriginProducer syncCustData2OriginProducer;
    private final IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService;
    private final IAcrcFormRuleService ruleService;

    @Autowired
    public AcrcCustDataServiceImpl(ISysCustDataLogService sysCustDataLogService,
                                   IAcrcFormSettlementDataService acrcFormSettlementDataService,
                                   IAcrcFormDiscountFeeService acrcFormDiscountFeeService,
                                   IAcrcFormMarketDataService acrcFormMarketDataService,
                                   IAcrcMdmService acrcMdmService,
                                   IAcrcFormBatchHeadService acrcFormBatchHeadService,
                                   HttpMuleService httpMuleService,
                                   SyncCustData2OriginProducer syncCustData2OriginProducer,
                                   IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService,
                                   IAcrcFormRuleService ruleService) {
        this.sysCustDataLogService = sysCustDataLogService;
        this.acrcFormSettlementDataService = acrcFormSettlementDataService;
        this.acrcFormDiscountFeeService = acrcFormDiscountFeeService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.acrcMdmService = acrcMdmService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.httpMuleService = httpMuleService;
        this.syncCustData2OriginProducer = syncCustData2OriginProducer;
        this.acrcFormMarketDataDeleService = acrcFormMarketDataDeleService;
        this.ruleService = ruleService;
    }

    /**
     * @MethodName: replaceKeys
     * @Description: 转换查询条件
     * @Author: yangmingrui
     * @Date: 2025/6/11 0:06
     * @param: filters
     * @param: isSettlement
     * @return: java.util.Map<java.lang.String, com.ruoyi.common.core.domain.MultiVauleFilterVo>
     */
    public static Map<String, MultiVauleFilterVo> replaceKeys(Map<String, MultiVauleFilterVo> filters, boolean isSettlement) {
        Map<String, MultiVauleFilterVo> newFilters = new HashMap<>();

        for (Map.Entry<String, MultiVauleFilterVo> entry : filters.entrySet()) {
            String key = entry.getKey();
            MultiVauleFilterVo value = entry.getValue();

            switch (key) {
                case "cust":
                    newFilters.put("sudf", value);
                    break;
                case "poNo":
                    if (isSettlement) {
                        newFilters.put("cgddh", value);
                    }
                    break;
                case "salesOrg":
                    newFilters.put("gsdm", value);
                    break;
                case "bolNo":
                    if (isSettlement) {
                        newFilters.put("sapTo", value);
                    }
                    break;
                case "docNo":
                    newFilters.put("djbh", value);
                    break;
                case "mrtl", "wlh":
                    if (isSettlement) {
                        newFilters.put("wlh", value);
                    } else {
                        newFilters.put("matnr", value);
                    }
                    break;
                case "sys":
                    newFilters.put("sysCode", value);
                    break;
                default:
                    newFilters.put(key, value); // 其他键保持不变
                    break;
            }
        }

        return newFilters;
    }

    /**
     * @MethodName: genMarkDeleFilters
     * @Description: 处理标记删除filter
     * @Author: yangmingrui
     * @Date: 2025/7/1 17:41
     * @param: filters
     * @return: java.util.Map<java.lang.String, com.ruoyi.common.core.domain.MultiVauleFilterVo>
     */
    public static Map<String, MultiVauleFilterVo> genMarkDeleFilters(Map<String, MultiVauleFilterVo> filters) {
        Map<String, MultiVauleFilterVo> newFilters = new HashMap<>();

        for (Map.Entry<String, MultiVauleFilterVo> entry : filters.entrySet()) {
            String key = entry.getKey();
            MultiVauleFilterVo value = entry.getValue();

            switch (key) {
                case "cust":
                    newFilters.put("sapCust", value);
                    break;
                case "grp":
                    newFilters.put("grpDesc", value);
                    break;
                default:
                    newFilters.put(key, value); // 其他键保持不变
                    break;
            }
        }

        return newFilters;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsbReturnMsg receiveAcrcCustData(AcrcCustDataForm acrcCustDataForm) throws Exception {
        EsbReturnMsg esbReturnMsg = new EsbReturnMsg();
        ResponseResult result = new ResponseResult();
        result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
        result.setResponseDesc("Success");
        List<ErrorInfo> errorInfoList = new ArrayList<>();
        boolean rslt = true;
        try {
            if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
                String transId = acrcCustDataForm.getTransId();
                if (StringUtils.isEmpty(transId)) {
                    rslt = false;
                    result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                    String error = "传输批次号TransId为空";
                    result.setResponseDesc(error);
                    esbReturnMsg.setRspRslt(result);
                } else {
                    String cspchSt = acrcCustDataForm.getStCspch();
                    String cspchDf = acrcCustDataForm.getDfCspch();
                    if (StringUtils.isEmpty(cspchSt) || StringUtils.isEmpty(cspchDf)) {
                        rslt = false;
                        result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                        String error = "折让费用批次号或收退货结算单批次号为空";
                        result.setResponseDesc(error);
                        esbReturnMsg.setRspRslt(result);
                    } else {
                        //首先判断抬头信息数量和行项目数量
                        int headFinalStmt =
                                null == acrcCustDataForm.getStNum() ? 0 : acrcCustDataForm.getStNum();
                        int headDsctFee =
                                null == acrcCustDataForm.getDfNum() ? 0 : acrcCustDataForm.getDfNum();
                        int listFinalStmt =
                                null == acrcCustDataForm.getStList() ? 0 : acrcCustDataForm.getStList().size();
                        int listDsctFee =
                                null == acrcCustDataForm.getDfList() ? 0 : acrcCustDataForm.getDfList().size();

                        if ((headFinalStmt != listFinalStmt) || (headDsctFee != listDsctFee)) {
                            rslt = false;
                            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                            result.setResponseDesc("抬头中数量和行项目数量不一致!");
                            esbReturnMsg = responseMsg(acrcCustDataForm, result, errorInfoList);
                        } else {
                            List<AcrcFormSettlementData> fsList = acrcCustDataForm.getStList();
                            List<AcrcFormDiscountFee> dfList = acrcCustDataForm.getDfList();

                            Timestamp createtime = acrcCustDataForm.getCreateTime();
                            String sourceSysId = acrcCustDataForm.getSourceSysId();

                            //判断关键字段是否为空
                            if (CollUtil.isNotEmpty(fsList)) {
                                String logPrex = "收退货结算单，传输批次号：" + cspchSt;
                                fsList.forEach(bean -> {
                                    bean.setCspch(cspchSt);
                                    bean.setSourceSysId(sourceSysId);
                                    bean.setCreateTime(createtime);
                                    // 校验数据
                                    String validStr = this.validSettlementData(bean, logPrex);

                                    if (StringUtils.isNotEmpty(validStr)) {
                                        ErrorInfo errorInfo = new ErrorInfo();
                                        errorInfo.setUuid(bean.getUuid());
                                        errorInfo.setInfo(validStr);
                                        errorInfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
                                        errorInfoList.add(errorInfo);
                                    }
                                });
                            }

                            if (CollUtil.isNotEmpty(dfList)) {
                                String logPrex = "折让费用，传输批次号：" + cspchDf;
                                dfList.forEach(bean -> {
                                    bean.setCspch(cspchDf);
                                    bean.setSourceSysId(sourceSysId);
                                    bean.setCreateTime(createtime);
                                    // 校验数据
                                    String validStr = this.validDiscountFee(bean, logPrex);
                                    if (StringUtils.isNotEmpty(validStr)) {
                                        ErrorInfo errorInfo = new ErrorInfo();
                                        errorInfo.setUuid(bean.getUuid());
                                        errorInfo.setInfo(validStr);
                                        errorInfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_DF);
                                        errorInfoList.add(errorInfo);
                                    }
                                });
                            }

                            if (!errorInfoList.isEmpty()) {
                                rslt = false;
                                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                                result.setResponseDesc("字段校验未通过：");
                                esbReturnMsg = responseMsg(acrcCustDataForm, result, errorInfoList);
                            }

                        }
                    }

                    if (rslt) {
                        EsbReturnMsg rs = saveAcrcCustData(acrcCustDataForm);
                        esbReturnMsg = responseMsg(acrcCustDataForm, rs.getRspRslt(), rs.getError_info());
                    }
                }
            } else {
                result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                result.setResponseDesc("接收到的客户对账数据为空!");
                esbReturnMsg.setRspRslt(result);
            }
        } catch (Exception e) {
            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
            result.setResponseDesc("客户对账数据接收异常!");
            esbReturnMsg.setRspRslt(result);
            log.error("接收客户对账数据执行receiveAcrcCustData方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        return esbReturnMsg;
    }

    /**
     * @MethodName: responseMsg
     * @Description: 封装返回信息
     * @Author: yangmingrui
     * @Date: 2023/12/27 14:01
     * @param: acrcCustDataForm
     * @param: result
     * @param: errList
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    private EsbReturnMsg responseMsg(AcrcCustDataForm acrcCustDataForm, ResponseResult result, List<ErrorInfo> errList) throws Exception {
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
            saveCustDataLog(acrcCustDataForm, result);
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
     * @Author: yangmingrui
     * @Date: 2023/12/27 14:31
     * @param: acrcCustDataForm
     * @param: result
     * @return: boolean
     */
    private boolean saveCustDataLog(AcrcCustDataForm acrcCustDataForm, ResponseResult result) throws Exception {
        boolean rslt = false;
        String zresult = "S";
        try {
            String responseCode = result.getResponseCode();
            if (AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS.equals(responseCode)) {
                zresult = "S";
            } else {
                zresult = "E";
            }

            if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
                String transId = acrcCustDataForm.getTransId();
                Timestamp createtime = acrcCustDataForm.getCreateTime();
                Timestamp currTimeStamp = createtime == null ? new Timestamp(System.currentTimeMillis()) : createtime;

                List<SysCustDataLog> logList = new ArrayList<>();
                String cspchSt = acrcCustDataForm.getStCspch();
                String sourceSysId = acrcCustDataForm.getSourceSysId();

                if (StringUtils.isNotEmpty(cspchSt)) {
                    SysCustDataLog sLog = new SysCustDataLog();
                    sLog.setCspch(cspchSt);
                    Integer numSt = acrcCustDataForm.getStNum();
                    sLog.setZnum(numSt == null ? 0 : numSt);
                    sLog.setTransId(transId);
                    sLog.setZtype(AcrcConstant.CUST_DATA_TBTYPE_ST);
                    sLog.setCreateTime(currTimeStamp);
                    sLog.setZresult(zresult);
                    sLog.setSourceSysId(sourceSysId);
                    logList.add(sLog);
                }

                String cspchDf = acrcCustDataForm.getDfCspch();

                if (StringUtils.isNotEmpty(cspchDf)) {
                    SysCustDataLog zLog = new SysCustDataLog();
                    zLog.setCspch(cspchDf);
                    Integer numDf = acrcCustDataForm.getDfNum();
                    zLog.setZnum(numDf == null ? 0 : numDf);
                    zLog.setTransId(transId);
                    zLog.setZtype(AcrcConstant.CUST_DATA_TBTYPE_DF);
                    zLog.setCreateTime(currTimeStamp);
                    zLog.setZresult(zresult);
                    zLog.setSourceSysId(sourceSysId);
                    logList.add(zLog);
                }
                rslt = sysCustDataLogService.saveBatch(logList);
            }
        } catch (Exception e) {
            log.error("接收客户对账数据执行saveCustDataLog方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        return rslt;
    }

    /**
     * @MethodName: validSettlementData
     * @Description: 校验收退货结算单
     * @Author: yangmingrui
     * @Date: 2023/12/27 16:11
     * @param: bean
     * @param: logPrex
     * @return: java.lang.String
     */
    private String validSettlementData(AcrcFormSettlementData bean, String logPrex) {
        StringBuilder tempBuff = new StringBuilder();
        boolean isValid = true;

        String gsdm = bean.getGsdm();//公司代码—即销售组织代码
        String sudf = bean.getSudf();//售达方
        String uuid = bean.getUuid();//uuid
        String scbj = bean.getScbj();//手动上传标记
        String sodf = bean.getSodf();//送达方

        if (StringUtils.isEmpty(gsdm)) {
            isValid = false;
            tempBuff.append("GSDM为空；");
        }
        if (StringUtils.isEmpty(sudf)) {
            isValid = false;
            tempBuff.append("SUDF为空；");
        }
        if (StringUtils.isEmpty(uuid)) {
            isValid = false;
            tempBuff.append("UUID为空；");
        }
        if (StringUtils.isEmpty(scbj)) {
            isValid = false;
            tempBuff.append("SCBJ为空；");
        }

        //添加业务校验
        if (Validator.hasChinese(gsdm)) {
            isValid = false;
            tempBuff.append("销售组织包含中文；");
        } else if (validLength(gsdm, 4)) {
            isValid = false;
            tempBuff.append("销售组织长度最大为4；");
        }

        if (Validator.hasChinese(sudf)) {
            isValid = false;
            tempBuff.append("售达方包含中文；");
        } else if (validLength(sudf, 10)) {
            isValid = false;
            tempBuff.append("售达方长度最大为10；");
        }

        if (Validator.hasChinese(sodf)) {
            isValid = false;
            tempBuff.append("送达方包含中文；");
        } else if (validLength(sodf, 10)) {
            isValid = false;
            tempBuff.append("送达方长度最大为10；");
        }
        String temp = logPrex + "，UUID=" + uuid + "的记录:";
        return isValid ? tempBuff.toString() : temp + tempBuff.toString();
    }

    /**
     * @MethodName: validDiscountFee
     * @Description: 校验折让费用
     * @Author: yangmingrui
     * @Date: 2023/12/27 16:10
     * @param: bean
     * @param: logPrex
     * @return: java.lang.String
     */
    private String validDiscountFee(AcrcFormDiscountFee bean, String logPrex) {
        StringBuilder tempBuff = new StringBuilder();
        boolean isValid = true;

        String gsdm = bean.getGsdm();//公司代码—即销售组织代码
        String sudf = bean.getSudf();//售达方
        String uuid = bean.getUuid();//uuid
        String scbj = bean.getScbj();//手动上传标记
        String sodf = bean.getSodf();//送达方

        if (StringUtils.isEmpty(gsdm)) {
            isValid = false;
            tempBuff.append("GSDM为空；");
        }
        if (StringUtils.isEmpty(sudf)) {
            isValid = false;
            tempBuff.append("SUDF为空；");
        }
        if (StringUtils.isEmpty(uuid)) {
            isValid = false;
            tempBuff.append("UUID为空；");
        }
        if (StringUtils.isEmpty(scbj)) {
            isValid = false;
            tempBuff.append("SCBJ为空；");
        }

        //添加业务校验
        if (Validator.hasChinese(gsdm)) {
            isValid = false;
            tempBuff.append("销售组织包含中文；");
        } else if (validLength(gsdm, 4)) {
            isValid = false;
            tempBuff.append("销售组织长度最大为4；");
        }

        if (Validator.hasChinese(sudf)) {
            isValid = false;
            tempBuff.append("售达方包含中文；");
        } else if (validLength(sudf, 10)) {
            isValid = false;
            tempBuff.append("售达方长度最大为10；");
        }

        if (Validator.hasChinese(sodf)) {
            isValid = false;
            tempBuff.append("送达方包含中文；");
        } else if (validLength(sodf, 10)) {
            isValid = false;
            tempBuff.append("送达方长度最大为10；");
        }

        //对于折让费用需要校验金额字段小数部分有效位数是2位
        BigDecimal zqws = bean.getZqws();//未税未含扣点金额
        BigDecimal zhws = bean.getZhws();//未税含扣点金额
        BigDecimal zqhs = bean.getZqhs();//含税未扣点
        BigDecimal zhhs = bean.getZhhs();//含税含扣点

        if (!isNumWith2Dec(zqws)) {
            isValid = false;
            tempBuff.append("折前未税金额小数位有效位数不能超过3位；");
        }

        if (!isNumWith2Dec(zhws)) {
            isValid = false;
            tempBuff.append("折后未税金额小数位有效位数不能超过3位；");
        }

        if (!isNumWith2Dec(zqhs)) {
            isValid = false;
            tempBuff.append("折前含税金额小数位有效位数不能超过3位；");
        }

        if (!isNumWith2Dec(zhhs)) {
            isValid = false;
            tempBuff.append("折后含税金额小数位有效位数不能超过3位；");
        }

        String temp = logPrex + "，UUID=" + uuid + "的记录:";
        return isValid ? tempBuff.toString() : temp + tempBuff.toString();
    }

    /**
     * @MethodName: saveAcrcCustData
     * @Description: 保存收退货结算单及折让费用数据
     * @Author: yangmingrui
     * @Date: 2023/12/27 21:29
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    private EsbReturnMsg saveAcrcCustData(AcrcCustDataForm acrcCustDataForm) throws Exception {
        EsbReturnMsg msg = new EsbReturnMsg();
        ResponseResult response = new ResponseResult();
        List<ErrorInfo> errInfoList = new ArrayList<>();

        try {
            List<AcrcFormSettlementData> fsList = acrcCustDataForm.getStList();
            List<AcrcFormDiscountFee> dfList = acrcCustDataForm.getDfList();
            errInfoList.addAll(dealSettlementData(fsList));
            errInfoList.addAll(dealDiscountFee(dfList));

            if (CollUtil.isEmpty(errInfoList)) {
                response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
                response.setResponseDesc("Success");
            } else {
                response.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED);
                response.setResponseDesc("TRANS_ID=" + acrcCustDataForm.getTransId() + "，客户对账数据存在保存失败的记录");
            }
        } catch (Exception e) {
            log.error("接收客户对账数据执行saveAcrcCustData方法时异常，异常信息：{}", e.toString());
            throw e;
        }

        msg.setRspRslt(response);
        msg.setError_info(errInfoList);
        return msg;
    }

    /**
     * @MethodName: dealSettlementData
     * @Description: 处理收退货结算单数据
     * @Author: yangmingrui
     * @Date: 2023/12/28 8:55
     * @param: fsList
     * @return: java.util.List<cn.wilmar.acrc.domain.ErrorInfo>
     */
    public List<ErrorInfo> dealSettlementData(List<AcrcFormSettlementData> fsList) throws Exception {
        List<ErrorInfo> errInfoList = new ArrayList<>();

        try {
            if (CollUtil.isNotEmpty(fsList)) {
                //数据处理
                fsList.forEach(bean -> {
                    String gsdm = bean.getGsdm();
                    String sudf = bean.getSudf();
                    String sodf = bean.getSodf();
                    //数据处理转换：销售组织转大写，售达方、送达方补充前导0至10位
                    bean.setGsdm(StringUtils.isNotEmpty(gsdm) ? gsdm.toUpperCase() : gsdm);
                    bean.setSudf(StringUtils.isNotEmpty(sudf) ? StrUtil.fillBefore(sudf, '0', 10) : sudf);
                    bean.setSodf(StringUtils.isNotEmpty(sodf) ? StrUtil.fillBefore(sodf, '0', 10) : sodf);
                });

                List<AcrcFormSettlementData> updateList = fsList.stream()
                        .filter(bean -> CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getGxbj()) || CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getDele())).toList();

                List<AcrcFormSettlementData> saveList = fsList.stream()
                        .filter(bean -> !CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getGxbj()) && !CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getDele())).toList();

                boolean rslt = true;
                if (CollUtil.isNotEmpty(updateList)) {
                    acrcFormSettlementDataService.updateBatch(updateList);
                }

                if (CollUtil.isNotEmpty(saveList)) {
                    rslt = acrcFormSettlementDataService.saveBatch(saveList);
                }

                if (!rslt) {
                    ErrorInfo errinfo = new ErrorInfo();
                    errinfo.setInfo("保存收退货结算信息失败；");
                    errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
                    errInfoList.add(errinfo);
                }
            }
        } catch (Exception e) {
            String message = e.getMessage();
            ErrorInfo errinfo = new ErrorInfo();
            errinfo.setInfo(message);
            errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
            errInfoList.add(errinfo);

            log.error("接收客户对账数据执行dealSettlementData方法时异常，异常信息：{}", e.toString());
            throw e;
        }

        return errInfoList;
    }

    /**
     * @MethodName: dealDiscountFee
     * @Description:
     * @Author: yangmingrui
     * @Date: 2023/12/28 8:55
     * @param: dfList
     * @return: java.util.List<cn.wilmar.acrc.domain.ErrorInfo>
     */
    public List<ErrorInfo> dealDiscountFee(List<AcrcFormDiscountFee> dfList) throws Exception {
        List<ErrorInfo> errInfoList = new ArrayList<>();
        try {
            if (CollUtil.isNotEmpty(dfList)) {
                dfList.forEach(bean -> {
                    String gsdm = bean.getGsdm();
                    String sudf = bean.getSudf();
                    String sodf = bean.getSodf();

                    //数据处理转换：销售组织转大写，售达方、送达方补充前导0至10位
                    bean.setGsdm(StringUtils.isNotEmpty(gsdm) ? gsdm.toUpperCase() : gsdm);
                    bean.setSudf(StringUtils.isNotEmpty(sudf) ? StrUtil.fillBefore(sudf, '0', 10) : sudf);
                    bean.setSodf(StringUtils.isNotEmpty(sodf) ? StrUtil.fillBefore(sodf, '0', 10) : sodf);
                });

                List<AcrcFormDiscountFee> updateList = dfList.stream()
                        .filter(bean -> CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getGxbj()) || CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getDele())).toList();

                List<AcrcFormDiscountFee> saveList = dfList.stream()
                        .filter(bean -> !CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getGxbj()) && !CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getDele())).toList();

                boolean rslt = true;
                if (CollUtil.isNotEmpty(updateList)) {
                    acrcFormDiscountFeeService.updateBatch(updateList);
                }

                if (CollUtil.isNotEmpty(saveList)) {
                    rslt = acrcFormDiscountFeeService.saveBatch(saveList);
                }

                if (!rslt) {
                    ErrorInfo errinfo = new ErrorInfo();
                    errinfo.setInfo("保存折让费用信息失败；");
                    errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_ST);
                    errInfoList.add(errinfo);
                }
            }
        } catch (Exception e) {
            String message = e.getMessage();
            ErrorInfo errinfo = new ErrorInfo();
            errinfo.setInfo(message);
            errinfo.setDataType(AcrcConstant.CUST_DATA_TBTYPE_DF);

            errInfoList.add(errinfo);
            log.error("接收客户对账数据执行dealDiscountFee方法时异常，异常信息：{}", e.toString());
            throw e;
        }

        return errInfoList;
    }

    /**
     * @MethodName: isNumWith2Dec
     * @Description: 判断是否是2位小数
     * @Author: yangmingrui
     * @Date: 2023/12/27 20:12
     * @param: num
     * @return: boolean
     */
    private boolean isNumWith2Dec(BigDecimal num) {
        if (null == num) {
            return true;
        } else {
            String strNum = num.toString();
            Pattern pattern = Pattern.compile("^(\\-)?\\d+(\\.\\d{1,2})?0*$");
            Matcher match = pattern.matcher(strNum);
            return match.matches();
        }
    }

    /**
     * @MethodName: validLength
     * @Description: 校验字符串是否是指定长度
     * @Author: yangmingrui
     * @Date: 2023/12/27 17:56
     * @param: str
     * @param: length
     * @return: boolean
     */
    private boolean validLength(String str, int length) {
        return StringUtils.isNotEmpty(str) && (str.length() - length) > 0;
    }

    @Override
    @Slave
    public List<AcrcFormMarketData> queryCustData(CustDataVO custDataVo) {
        List<AcrcFormMarketData> list = new ArrayList<>();
        //查询收退货结算单数据
        AcrcFormSettlementData stFilter = new AcrcFormSettlementData();
        stFilter.setGsdm(custDataVo.getSalesOrg());
        stFilter.setSudf(custDataVo.getCust());
        stFilter.setIsAcct(custDataVo.getIsAcct());
        list.addAll(BatchFormUtils.changeSettleToMktData(acrcFormSettlementDataService.getSettlementData(stFilter)));

        //查询折让费用数据
        AcrcFormDiscountFee dfFilter = new AcrcFormDiscountFee();
        dfFilter.setGsdm(custDataVo.getSalesOrg());
        dfFilter.setSudf(custDataVo.getCust());
        dfFilter.setIsAcct(custDataVo.getIsAcct());
        list.addAll(BatchFormUtils.changeDisctFeeToMktData(acrcFormDiscountFeeService.getDiscountFeeData(dfFilter)));

        //过滤标记删除的数据，排除数量金额都为0的数据
        if (CollUtil.isNotEmpty(list)) {
            list = list.stream().filter(bean -> !CommonConstants.YES_FLAG.equalsIgnoreCase(bean.getSlDele())
                    && !BatchFormUtils.isNumAmtAllZero(bean)).toList();
        }

        return list;
    }

    @Override
    public boolean updateCustDataAcctFlag(boolean isDelete, List<AcrcFormMarketData> list) throws Exception {
        boolean rs = true;
        try {
            //收退货结算单
            List<AcrcFormMarketData> stList;
            //折让费用
            List<AcrcFormMarketData> dfList;
            //已对账标记：1-是；0-否；
            int isAcct = isDelete ? 0 : 1;
            //收退货结算单
            stList = list.stream().filter(bean -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(bean.getSlDataType())).toList();
            //折让费用
            dfList = list.stream().filter(bean -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(bean.getSlDataType())).toList();

            //执行更新
            if (CollUtil.isNotEmpty(stList)) {
                acrcFormSettlementDataService.updateAcctFlag(isAcct, stList);
            }
            if (CollUtil.isNotEmpty(dfList)) {
                acrcFormDiscountFeeService.updateAcctFlag(isAcct, dfList);
            }
        } catch (Exception e) {
            throw e;
        }
        return rs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean joinBatch(AcrcRuleForm ruleForm, List<AcrcFormSettlementData> stList, List<AcrcFormDiscountFee> dfList, List<String> msgList) {
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(stList) || CollUtil.isNotEmpty(dfList)) {
                String batchNo = StringUtils.EMPTY;
                List<AcrcFormMarketData> list = new ArrayList<>();
                if (CollUtil.isNotEmpty(stList)) {
                    list = BatchFormUtils.changeSettleToMktData(stList);
                    //转换待对账数据最小包装单位数量
                    String checkStr = BatchFormUtils.convertMktUnit(ruleForm.getBalanceCompareNumberType(), list);
                    //checkStr返回的是没有物料映射的物料编码，不执行后续操作，直接结束
                    if (StringUtils.isNotEmpty(checkStr)) {
                        checkStr = "物料编码：" + checkStr + "没有物料单位转换系数，请检查！";
                        msgList.add(checkStr);
                        return false;
                    }
                    acrcFormSettlementDataService.saveOrUpdateBatch(stList);
                    //加入对账批次时，需要更新MtchKey,groupNo
                    batchNo = stList.getFirst().getBatchNo();
                }
//                List<BillMergeDataDTO> billMergeData = new ArrayList<>();
                if (CollUtil.isNotEmpty(dfList)) {
                    List<AcrcFormMarketData> zrList = BatchFormUtils.changeDisctFeeToMktData(dfList);
                    //票折合并数据处理
                    //处理票折数据数据合并
                    String saleOrg = ruleForm.getSalesOrg();
                    String cust = ruleForm.getCustomer();
                    String bu = ruleForm.getBu();
                    //得到合并后的票折数据
//                    billMergeData = BatchFormUtils.mergeBillDiscountData(saleOrg, cust, bu, zrList);
                    CollUtil.addAll(list, zrList);
                    if (CollUtil.isNotEmpty(list)) {
                        acrcFormDiscountFeeService.saveOrUpdateBatch(dfList);
                        //加入对账批次时，需要更新MtchKey,groupNo
                        batchNo = dfList.getFirst().getBatchNo();
//                        //保存合并后的票折数据
//                        IAcrcBatchFormService acrcBatchFormService = SpringUtils.getBean(IAcrcBatchFormService.class);
//                        acrcBatchFormService.saveBillMergeData(batchNo, billMergeData);
                    }
                }

                if (StringUtils.isNotEmpty(batchNo)) {
                    AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                    //查询物料扩展映射表
                    String saleOrg = batchHead.getSalesOrg();
                    String cust = batchHead.getCust();
                    String bu = batchHead.getBu();
                    Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                    Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, true);
                    for (AcrcFormMarketData bean : list) {
                        String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_MARKET, bean, mrtlMap, false);
                        bean.setMtchKey(acctKey);
                        Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                        bean.setGroupNo(grpNo);
                        bean.setSysCode(ruleForm.getSysCode());
                        bean.setSysTxt(ruleForm.getSysTxt());
                        bean.setBu(ruleForm.getBu());
                        bean.setBuTxt(ruleForm.getBuTxt());
                        bean.setGrpDesc(ruleForm.getGrpDesc());
                    }
                }
                acrcFormMarketDataService.coverMarketData(list);
                acrcFormSettlementDataService.updateAcctFlag(1, list);
                acrcFormDiscountFeeService.updateAcctFlag(1, list);
//                //票折合并明细数据更新对账标记
//                List<AcrcFormMarketData> mergeDatailList = BatchFormUtils.getMergeDetail(billMergeData);
//                if(CollUtil.isNotEmpty(mergeDatailList)){
//                    acrcFormDiscountFeeService.updateAcctFlag(1, mergeDatailList);
//                }
            }
        } catch (Exception e) {
            log.error("接收客户对账数据执行joinBatch方法时异常，异常信息：{}", e.toString());
            throw e;
        }
        return rs;
    }

    @Override
    public EsbReturnMsg syncCustData2Origin(AcrcCustDataForm acrcCustDataForm) throws Exception {
        EsbReturnMsg returnMsg = new EsbReturnMsg();
        ResponseResult rsp = new ResponseResult();
        rsp.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
        returnMsg.setRspRslt(rsp);
        log.info("接收客户对账数据执行syncCustData2Origin方法开始");
        if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.CCP2_FI_ACCT_DATA_URL);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, acrcCustDataForm.getSourceSysId());
            headers.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
            String transId = acrcCustDataForm.getTransId();
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(acrcCustDataForm);
            String rsMsg = httpMuleService.doPost(uri, jsonStr, headers, "2.0对账结算数据接口", InterfaceType.MARKET_DATA);
            if (StringUtils.isNotEmpty(rsMsg)) {
                returnMsg = JSONUtil.toBean(rsMsg, EsbReturnMsg.class);
            }
        }
        return returnMsg;
    }

    @Override
    public void sendCustDataToFssc2(AcrcCustDataForm acrcCustDataForm) {
        //数据接收后，需要同步数据至2.0
        dealCustData(acrcCustDataForm);
        RabbitmqMessageEntity<AcrcCustDataForm> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setRoutingKey(RabbitmqSyncCustDataConfig.ROUTING_KEY);
        messageEntity.setData(acrcCustDataForm);
        syncCustData2OriginProducer.sendSyncCustData(messageEntity);
    }

    @Async("acrcTaskExecutor")
    @Override
    public void markDeleteCustData(EsbReturnMsg receiveResult, AcrcCustDataForm acrcCustDataForm) {
        try {
            /* *
             * 1、被作废的数据可以找到对账批次号
             * 1.1、对账批次状态不是对账中（状态是对账完成）：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
             * 1.2、对账批次状态是对账中
             * 1.2.1、检查被商联标记删除的数据是不是在审批中的单据中，且状态=已取消待更新，
             * 若是，则直接删除（此场景表明，用户已经对数据进行标记，同时客户也发现数据错误进行了删除）
             * 1.2.2、若1.2.1校验为否，则检查对账批次是否有审批中的单据
             * 1.2.2.1、若无审批中的单据，则直接将数据标记删除
             * 1.2.2.2、若有审批中的单据，判断单据类型，单据类型存在无法匹配，则直接在无法匹配流程中标记删除（弹窗、倒计时结束后自动更新）；
             * 若单据类型不存在无法匹配，则触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
             * 2、被作废的数据找不到对账批次号，则直接标记删除
             */
            if (ObjectUtil.isNotEmpty(receiveResult) && ObjectUtil.isNotEmpty(acrcCustDataForm)) {
                if (ObjectUtil.isNotEmpty(receiveResult.getRspRslt())) {
                    String responseCode = receiveResult.getRspRslt().getResponseCode();
                    //数据接收成功入库了后才处理打了删除标记的数据
                    if (AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS.equals(responseCode)) {
                        //获取打了删除标记的数据
                        List<AcrcFormMarketData> deleList = getMarkDeleUuidList(acrcCustDataForm);
                        if (CollUtil.isNotEmpty(deleList)) {
                            //需要标记删除数据
                            List<AcrcFormMarketData> markDeleList = new ArrayList<>();
                            //需要
                            List<AcrcFormMarketData> noticeAcctList = new ArrayList<>();
                            // 查询打了删除标记的数据批次信息
                            List<String> uuidList = deleList.stream().map(AcrcFormMarketData::getSlNo).toList();
                            List<AcrcFormMarketData> batchList = acrcFormMarketDataService.queryCustDataByUuid(uuidList);
                            if (CollUtil.isNotEmpty(batchList)) {
                                //批次中和不在批次中的要区分处理
                                Set<String> uuidsToRemove = new HashSet<>();
                                for (AcrcFormMarketData data : batchList) {
                                    uuidsToRemove.add(data.getSlNo());
                                }
                                List<AcrcFormMarketData> unBatchList = deleList.stream().filter(
                                        data -> !uuidsToRemove.contains(data.getSlNo())).toList();
                                if (CollUtil.isNotEmpty(unBatchList)) {
                                    markDeleList.addAll(unBatchList);
                                }
                                //批次中的数据处理
                                dealInBatchDeleteData(batchList, markDeleList, noticeAcctList);
                            } else {
                                //没有在对账批次中的数据，则直接标记删除
                                markDeleList.addAll(deleList);
                            }

                            // 处理需要处理的标记删除数据
                            if (CollUtil.isNotEmpty(noticeAcctList)) {
                                //TODO
                            }
                            // 等待处理的需要触发通知对账流程的数据
                            if (CollUtil.isNotEmpty(markDeleList)) {
                                //标记删除数据单独存表
                                List<AcrcFormMarketDataDele> deleteList = BatchFormUtils.changeToMarkDele(
                                        markDeleList, AcrcConstant.DELE_RESON_TXT_SYS, UserConstants.SYS_USER);
                                acrcFormMarketDataDeleService.coverMarketDataDele(deleteList);
                                acrcFormMarketDataService.removeBatchByIds(markDeleList);
                                //由于可能有未对账数据直接标记删除，所以需要更新对账标记
                                IAcrcCustDataService custDataService = (IAcrcCustDataService) AopContext.currentProxy();
                                custDataService.updateCustDataAcctFlag(false, markDeleList);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("处理标记删除数据异常", e);
            throw new ServiceException("处理标记删除数据异常");
        }
    }

    @Override
    public Map convertTemplateData(int haveBillDiscount, boolean ruleExists, AcrcRuleForm acrcRuleForm) {
        Map exportMap = new LinkedHashMap<>();
        SettlementDataVO filter = new SettlementDataVO();
        List<CustDataTemplate> sList = acrcFormSettlementDataService.genCustUploadData(ruleExists, acrcRuleForm);
        exportMap.put("收退货", sList);
        if (1 == haveBillDiscount) {
            List<AcrcFormDiscountFeeDTO> zList = acrcFormDiscountFeeService.genCustUploadData(ruleExists, acrcRuleForm);
            exportMap.put("票折费用", zList);
        }
        return exportMap;
    }

    @Override
    public String checkUploadCustData(AcrcRuleForm acrcRuleForm, AcrcCustDataFormDTO acrcCustDataForm) {
        List<CustDataTemplate> stExcelList = acrcCustDataForm.getStExcelList();
        List<AcrcFormDiscountFeeDTO> dfExcelList = acrcCustDataForm.getDfExcelList();
        //是否有票折数据
        int haveBillDiscount = ObjectUtil.isNotEmpty(acrcRuleForm)
                ? NumberUtil.nullToZero(acrcRuleForm.getHaveBillDiscount()) : 0;

        Map<String, String> map = new HashMap<>();
        //先校验一致性
        if (CollUtil.isNotEmpty(stExcelList)) {
            for (CustDataTemplate bean : stExcelList) {
                String key = String.join(AcrcConstant.STR_CONNECTOR, bean.getGsdm(), bean.getSudf(), bean.getBu(), bean.getDjbh(), bean.getBatchNo(), bean.getRuleItem());
                map.put(key, key);
            }
        }
        //对账规则有票折数据才校验
        if (haveBillDiscount == 1 && CollUtil.isNotEmpty(dfExcelList)) {
            for (AcrcFormDiscountFeeDTO bean : dfExcelList) {
                String key = String.join(AcrcConstant.STR_CONNECTOR, bean.getGsdm(), bean.getSudf(), bean.getBu(), bean.getDjbh(), bean.getBatchNo(), bean.getRuleItem());
                map.put(key, key);
            }
        }

        //说退货数据和折让费用数据销售组织+客户+事业部+对账批次+对账规则都要一致
        if (map.size() > 1) {
            return " 销售组织、客户、事业部、结算单号、对账批次和对账规则需要完全一致！";
        }

        StringBuilder sbd = new StringBuilder();

        // 收退货数据校验
        if (CollUtil.isNotEmpty(stExcelList)) {
            ReturnMsg returnMsg = acrcFormSettlementDataService.checkUploadCustData(acrcRuleForm, stExcelList);
            if (StacConstant.COMM_RESULT_E.equals(returnMsg.getEmType())) {
                //检查不通过，返回报错消息
                sbd.append("收退货：" + returnMsg.getEmMsg());
            }
        }

        // 折让费用数据校验,如果haveBillDiscount是1，可以没有票折数据，但如果haveBillDiscount=0，必须没有票折数据
        if (haveBillDiscount == 0 && CollUtil.isNotEmpty(dfExcelList)) {
            sbd.append("当前客户没有票折数据，不需要上传！");
        }
        //对账规则有票折数据才校验
        if (haveBillDiscount == 1 && CollUtil.isNotEmpty(dfExcelList)) {
            ReturnMsg returnMsg = acrcFormDiscountFeeService.checkUploadCustData(acrcRuleForm, dfExcelList);
            if (StacConstant.COMM_RESULT_E.equals(returnMsg.getEmType())) {
                //检查不通过，返回报错消息
                sbd.append("票折费用：" + returnMsg.getEmMsg());
            }
        }

        return sbd.toString();
    }

    @Override
    public void checkTemplateVersion(MultipartFile file, String salesOrg, String syb, String customer, boolean isNoticeAcct) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
        } catch (IOException e) {
            throw new ServiceException(e.getMessage());
        }
        // 读取收退货表头和示例
        AcrcCustDataTemplateDataListener<CustDataTemplate> inputStListener = new AcrcCustDataTemplateDataListener<>();
        ExcelReaderBuilder inpuStRead = EasyExcelFactory.read(inputStream, CustDataTemplate.class, inputStListener);
        try {
            inpuStRead.sheet(0).doRead();
        } catch (ExcelDataConvertException e) {
            throw new ServiceException(StringUtils.format("第{}行，第{}列数据格式错误！", e.getRowIndex() + 1, e.getColumnIndex() + 1));
        }
        Map<Integer, String> stHeadMap = inputStListener.getHead();
        String inputStHeadStr = stHeadMap.isEmpty() ? null : stHeadMap.toString();
        String inputStCheckDataStr = inputStListener.getCheckData();
        CustDataTemplate stFirstRowData = inputStListener.getFirstRowData();
        // 读取票折表头和示例
        try {
            inputStream = file.getInputStream();
        } catch (IOException e) {
            throw new ServiceException(e.getMessage());
        }
        AcrcCustDataTemplateDataListener<AcrcFormDiscountFeeDTO> inputDfListener = new AcrcCustDataTemplateDataListener<>();
        ExcelReaderBuilder inputDfRead = EasyExcelFactory.read(inputStream, AcrcFormDiscountFeeDTO.class, inputDfListener);
        try {
            inputDfRead.sheet(1).doRead();
        } catch (ExcelDataConvertException e) {
            throw new ServiceException(StringUtils.format("第{}行，第{}列数据格式错误！", e.getRowIndex() + 1, e.getColumnIndex() + 1));
        }

        Map<Integer, String> dfHeadMap = inputDfListener.getHead();
        String inputDfHeadStr = dfHeadMap.isEmpty() ? null : dfHeadMap.toString();
        String inputDfCheckDataStr = inputDfListener.getCheckData();
        AcrcFormDiscountFeeDTO dfFirstRowData = inputDfListener.getFirstRowData();
        // 销售组织
        String gsdm = null;
        // 事业部
        String bu = null;
        // 客户
        String sudf = null;
        if (isNoticeAcct) {
            gsdm = salesOrg;
            bu = syb;
            sudf = customer;
        } else {
            if (ObjectUtil.isNotEmpty(stFirstRowData)) {
                gsdm = stFirstRowData.getGsdm();
                bu = stFirstRowData.getBu();
                sudf = stFirstRowData.getSudf();
            } else if (ObjectUtil.isNotEmpty(dfFirstRowData)) {
                gsdm = dfFirstRowData.getGsdm();
                bu = dfFirstRowData.getBu();
                sudf = dfFirstRowData.getSudf();
            }
        }

        if (StringUtils.isEmpty(gsdm) || StringUtils.isEmpty(bu) || StringUtils.isEmpty(sudf)) {
            throw new ServiceException("销售组织、客户、事业部不能为空！");
        }

        //按销售组织，事业部，客户获取智能对账系统配置
        int haveBillDiscount;
        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(gsdm, bu, sudf);
        if (ObjectUtil.isEmpty(acrcRuleForm)) {
            if (isNoticeAcct) {
                throw new ServiceException(MessageFormat.format("根据销售组织：{0}，事业部：{1}和客户：{2}获取客户结算规则失败，请检查！", gsdm, bu, sudf));
            } else {
                throw new ServiceException(MessageFormat.format("根据第三行数据的销售组织：{0}，事业部：{1}和客户：{2}获取客户结算规则失败，请检查！", gsdm, bu, sudf));
            }
        } else {
            haveBillDiscount = NumberUtil.nullToZero(acrcRuleForm.getHaveBillDiscount());
        }
        // 获取导出模板示例数据
        Map<String, List<CustDataTemplate>> dataMap = convertTemplateData(haveBillDiscount, true, acrcRuleForm);
        // 生成收退货导出模板
        ByteArrayOutputStream stOut = new ByteArrayOutputStream();
        ExcelWriterBuilder write = EasyExcelFactory.write(stOut, CustDataTemplate.class);
        write.sheet(0).doWrite(dataMap.get(AcrcConstant.CUST_DATA_TEMPLATE_SHEET_NAME_ST));
        //创建inputStream流
        InputStream stIs = new ByteArrayInputStream(stOut.toByteArray());

        // 读取收退货模板表头和示例
        AcrcCustDataTemplateDataListener<CustDataTemplate> templateStListener = new AcrcCustDataTemplateDataListener<>();
        ExcelReaderBuilder templateStRead = EasyExcelFactory.read(stIs, CustDataTemplate.class, templateStListener);
        try {
            // 读取收退货数据
            templateStRead.sheet(0).doRead();
        } catch (Exception e) {
            // 由于要中断读取，所以不能抛出异常
            log.info(e.getMessage());
        }
        String templateStHeadStr = templateStListener.getHead().toString();
        String templateStCheckDataStr = templateStListener.getCheckData();
        if (StringUtils.isNotEmpty(inputStHeadStr)
                && (!templateStHeadStr.equals(inputStHeadStr) || !inputStCheckDataStr.equals(templateStCheckDataStr))) {
            throw new ServiceException("导入模板与当前模板不一致，请重新下载模板！");
        }

        // 读取导入模板的票折费用数据标题和示例
        if (1 == haveBillDiscount) {
            // 生成票折导出模板
            ByteArrayOutputStream dfOut = new ByteArrayOutputStream();
            ExcelWriterBuilder writeDf = EasyExcelFactory.write(dfOut, AcrcFormDiscountFeeDTO.class);
            writeDf.sheet(0).doWrite(dataMap.get(AcrcConstant.CUST_DATA_TEMPLATE_SHEET_NAME_DF));
            //创建inputStream流
            InputStream dfIs = new ByteArrayInputStream(dfOut.toByteArray());

            // 读取票折模板表头和示例
            AcrcCustDataTemplateDataListener<AcrcFormDiscountFeeDTO> templateDfListener = new AcrcCustDataTemplateDataListener<>();
            ExcelReaderBuilder templateDfRead = EasyExcelFactory.read(dfIs, AcrcFormDiscountFeeDTO.class, templateDfListener);
            try {
                templateDfRead.sheet(0).doRead();
            } catch (Exception e) {
                // 由于要中断读取，所以不能抛出异常
                log.info(e.getMessage());
            }
            String templateDfHeadStr = templateDfListener.getHead().toString();
            String templateDfCheckDataStr = templateDfListener.getCheckData();
            if (StringUtils.isNotEmpty(inputDfHeadStr)
                    && (!templateDfHeadStr.equals(inputDfHeadStr) || !inputDfCheckDataStr.equals(templateDfCheckDataStr))) {
                throw new ServiceException("导入模板与当前模板不一致，请重新下载模板！");
            }
        }
    }

    /**
     * @MethodName: getMarkDeleUuidList
     * @Description: 获取标记删除数据的uuid列表
     * @Author: yangmingrui
     * @Date: 2024/11/12 22:49
     * @param: acrcCustDataForm
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    private List<AcrcFormMarketData> getMarkDeleUuidList(AcrcCustDataForm acrcCustDataForm) {
        List<AcrcFormMarketData> markDeleList = new ArrayList<>();
        List<AcrcFormSettlementData> stList = acrcCustDataForm.getStList();
        if (CollUtil.isNotEmpty(stList)) {
            List<AcrcFormSettlementData> markDeleStList = stList.stream().filter(
                    obj -> CommonConstants.YES_FLAG.equals(obj.getDele())).toList();
            if (CollUtil.isNotEmpty(markDeleStList)) {
                markDeleList.addAll(BatchFormUtils.changeSettleToMktData(markDeleStList));
            }
        }

        List<AcrcFormDiscountFee> dfList = acrcCustDataForm.getDfList();
        if (CollUtil.isNotEmpty(dfList)) {
            List<AcrcFormDiscountFee> markDeleZrList = dfList.stream().filter(
                    obj -> CommonConstants.YES_FLAG.equals(obj.getDele())).toList();
            if (CollUtil.isNotEmpty(markDeleZrList)) {
                markDeleList.addAll(BatchFormUtils.changeDisctFeeToMktData(markDeleZrList));
            }
        }

        return markDeleList;
    }

    private void dealCustData(AcrcCustDataForm acrcCustDataForm) {
        if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
            acrcCustDataForm.setCreateTime(null);
            List<AcrcFormSettlementData> stList = acrcCustDataForm.getStList();
            if (CollUtil.isNotEmpty(stList)) {
                stList.forEach(bean -> bean.setCreateTime(null));
            }
            List<AcrcFormDiscountFee> dfList = acrcCustDataForm.getDfList();
            if (CollUtil.isNotEmpty(dfList)) {
                dfList.forEach(bean -> {
                    bean.setCreateTime(null);
                    bean.setZqhs(NumberUtil.round(bean.getZqhs(), 2));
                    bean.setZqws(NumberUtil.round(bean.getZqws(), 2));
                    bean.setZhhs(NumberUtil.round(bean.getZhhs(), 2));
                    bean.setZhws(NumberUtil.round(bean.getZhws(), 2));
                });
            }
        }
    }

    /**
     * @MethodName: dealInBatchDeleteData
     * @Description: 已经在批次中的打了删除标记的客户数据处理
     * @Author: yangmingrui
     * @Date: 2024/11/13 15:38
     * @param: batchList
     */
    private void dealInBatchDeleteData(List<AcrcFormMarketData> batchList, List<AcrcFormMarketData> markDeleList,
                                       List<AcrcFormMarketData> noticeAcctList) {
        /* *
         * 1.1、对账批次状态不是对账中（状态是对账完成）：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
         * 1.2、对账批次状态是对账中
         * 1.2.1、检查被商联标记删除的数据是不是在审批中的单据中，且状态=已取消待更新，
         * 若是，则直接删除（此场景表明，用户已经对数据进行标记，同时客户也发现数据错误进行了删除）
         * 1.2.2、若1.2.1校验为否，则检查对账批次是否有审批中的单据
         * 1.2.2.1、若无审批中的单据，则直接将数据标记删除
         * 1.2.2.2、若有审批中的单据，判断单据类型，单据类型存在无法匹配，则直接在无法匹配流程中标记删除（弹窗、倒计时结束后自动更新）；
         * 若单据类型不存在无法匹配，则触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
         */
        //获取批次信息
        List<String> batchNoList = batchList.stream().map(AcrcFormMarketData::getBatchNo)
                .filter(StringUtil::isNotEmpty).distinct().toList();
        Map<String, AcrcFormBatchHead> headMap = new HashMap<>();
        if (CollUtil.isNotEmpty(batchNoList)) {
            List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.queryHeadByList(batchNoList);
            headMap = headList.stream().collect(Collectors.toMap(AcrcFormBatchHead::getBatchNo, obj -> obj,
                    (existing, replacement) -> existing));
            for (AcrcFormMarketData bean : batchList) {
                String batchNo = bean.getBatchNo();
                String sourceType = bean.getSourceType();
                String slDataType = bean.getSlDataType();
                String voucherType = bean.getVoucherType();
                if (headMap.containsKey(batchNo)) {
                    int isSubmit = NumberUtil.nullToZero(headMap.get(batchNo).getIsSubmit());
                    if (1 == isSubmit) {
                        //等待触发通知对账流程
                        noticeAcctList.add(bean);
                    } else {
                        List<String> excludeList = new ArrayList<>();
                        excludeList.add(AcrcProcTypeEnum.AR0801.getProcType());
                        boolean subProcFinished = BatchFormUtils.isBatchSubProcFinished(batchNo, excludeList);
                        if (subProcFinished) {
                            //等待触发通知对账流程
                            noticeAcctList.add(bean);
                        } else {
                            //根据数据类型判断，收退货，实销实补，折让费用
                            if ((AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(slDataType)
                                    && !AcrcConstant.SETTLEMENT_TYPE_ASRC.equals(voucherType)
                                    && BatchFormUtils.hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH))
                                    || (AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(slDataType)
                                    && AcrcConstant.SETTLEMENT_TYPE_ASRC.equals(voucherType)
                                    && BatchFormUtils.hasInProcFlow(batchNo, AcrcProcTypeEnum.AR06.getProcType()))
                                    || (AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(slDataType)
                                    && BatchFormUtils.hasInProcFlow(batchNo, AcrcProcTypeEnum.AR05.getProcType()))) {
                                if (AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(sourceType)) {
                                    //检查被商联标记删除的数据是不是在审批中的单据中，且状态=已取消待更新则直接删除
                                    markDeleList.add(bean);
                                } else {
                                    //等待触发通知对账流程
                                    noticeAcctList.add(bean);
                                }
                            } else {
                                //等待触发通知对账流程
                                noticeAcctList.add(bean);
                            }
                        }


                    }
                }
            }
        }
    }

    @Override
    public ReturnMsg checkAndUpload(AcrcCustDataFormDTO acrcCustDataForm) {
        ReturnMsg returnMsg = new ReturnMsg();
        List<CustDataTemplate> stExcelList = acrcCustDataForm.getStExcelList();
        List<AcrcFormDiscountFeeDTO> dfExcelList = acrcCustDataForm.getDfExcelList();
        if (CollUtil.isEmpty(stExcelList) && CollUtil.isEmpty(dfExcelList)) {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage("上传数据为空，请检查！");
            return returnMsg;
        }
        //查询对账规则是否包含票折数据
        AcrcRuleForm acrcRuleForm = TicketDiscountUtils.queryAcrcRuleForm(acrcCustDataForm);
        //未获取到智能对账系统配置时，返回异常消息
        if (ObjectUtil.isEmpty(acrcRuleForm)) {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage("获取客户结算规则失败，请检查！");
            return returnMsg;
        }
        String checkStr = SpringUtils.getAopProxy(this).checkUploadCustData(acrcRuleForm, acrcCustDataForm);
        if (StringUtils.isNotEmpty(checkStr)) {
            //检查不通过，返回报错消息
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage(checkStr);
            return returnMsg;
        }

        BaseBatchVO filter = TicketDiscountUtils.genFiter(acrcCustDataForm);
        String batchNo = filter.getBatchNo();
        if (StringUtils.isNotEmpty(batchNo)) {
            //按对账批次号查询对账批次
            AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isEmpty(batchHead)) {
                //未查询到对账批次号，直接返回
                returnMsg.setEmType(StacConstant.COMM_RESULT_E);
                returnMsg.setEmMessage(MessageUtil.getMessage(StacConstant.DELIMITER,
                        AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON,
                        AcrcRuleConstant.NOT_FOUND,
                        AcrcRuleConstant.BATCH_NO));
            }
            if (AcrcConstant.IS_SUBMIT_Y == batchHead.getIsSubmit()) {
                returnMsg.setEmType(StacConstant.COMM_RESULT_E);
                returnMsg.setEmMessage(MessageUtil.getMessageParam(AcrcRuleConstant.CAN_NOT_JOIN_BATCH, batchNo));
                //对账批次号已提交金税开票，不能加入对账批次
                return returnMsg;
            }
        }
        //上传数据转换为卖场数据
        List<AcrcFormSettlementData> settlementDataList = acrcFormSettlementDataService.convertUploadData(acrcRuleForm, acrcCustDataForm.getStExcelList());
        List<AcrcFormDiscountFee> discountFeeList = acrcFormDiscountFeeService.convertUploadData(acrcRuleForm, acrcCustDataForm.getDfExcelList());

        //先保存客户数据
        SpringUtils.getAopProxy(this).saveUploadCustData(batchNo, settlementDataList, discountFeeList);

        List<AcrcFormMarketData> list = BatchFormUtils.changeSettleToMktData(settlementDataList);
        CollUtil.addAll(list, BatchFormUtils.changeDisctFeeToMktData(discountFeeList));
        IAcrcBatchBizLogicService batchBizLogicService = SpringUtils.getBean(IAcrcBatchBizLogicService.class);
        returnMsg = batchBizLogicService.joinSpecifiedBatch(acrcRuleForm, filter, settlementDataList, discountFeeList, list);
        if (!StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType()) && StringUtils.isEmpty(batchNo)) {
            //如果失败则删除上传的客户数据，待用户重新上传
            SpringUtils.getAopProxy(this).delteCustDataByUuid(settlementDataList, discountFeeList);
        }
        return returnMsg;
    }

    @Override
    public List<AcrcFormMarketDataDele> getUnAcctMarketData(Map<String, MultiVauleFilterVo> filter) {
        if (ObjectUtil.isEmpty(filter)) {
            return Collections.emptyList();
        }
        List<AcrcFormMarketDataDele> list = new ArrayList<>();
        String searchType = getSearchType(filter);
        //查询客户未对账数据包含3部分：1、收退货结算单； 2、折让费用； 3、标记删除数据
        if (StringUtils.isEmpty(searchType) || "3".equals(searchType)) {
            Map<String, MultiVauleFilterVo> baseFilter = transferMultiFilter(filter);
            //1、查询收退货结算单数据
            Map<String, MultiVauleFilterVo> stFilter = replaceKeys(baseFilter, true);
            LambdaQueryWrapper<AcrcFormSettlementData> stQueryWrapper = MultiVauleFilterUtil.buildFilterConditions(
                    stFilter, AcrcFormSettlementData.class);
            stQueryWrapper.eq(AcrcFormSettlementData::getIsAcct, 0);
            List<AcrcFormSettlementData> stList = acrcFormSettlementDataService.list(stQueryWrapper);
            CollUtil.addAll(list, BatchFormUtils.changeSettleToMktDeleData(stList));

            //2、查询折让费用数据
            //折让费用不包含采购订单号，提单号，如果查询条件包含采购订单号、提单号，则查询折让费用数据为空
            if (!filter.containsKey("poNo") && !filter.containsKey("bolNo")) {
                Map<String, MultiVauleFilterVo> zrFilter = replaceKeys(baseFilter, false);
                LambdaQueryWrapper<AcrcFormDiscountFee> zrQueryWrapper = MultiVauleFilterUtil.buildFilterConditions(
                        zrFilter, AcrcFormDiscountFee.class);
                zrQueryWrapper.eq(AcrcFormDiscountFee::getIsAcct, 0);
                List<AcrcFormDiscountFee> zrList = acrcFormDiscountFeeService.list(zrQueryWrapper);
                if (CollUtil.isNotEmpty(zrList)) {
                    CollUtil.addAll(list, BatchFormUtils.changeDisctFeeToMktDeleData(zrList));
                }
            }
        }

        if (StringUtils.isEmpty(searchType) || "4".equals(searchType)) {
            //3、查询标记删除数据
            Map<String, MultiVauleFilterVo> markDeleFilter = genMarkDeleFilters(filter);
            LambdaQueryWrapper<AcrcFormMarketDataDele> queryWrapper = MultiVauleFilterUtil.buildFilterConditions(
                    markDeleFilter, AcrcFormMarketDataDele.class);
            List<AcrcFormMarketDataDele> deleList = acrcFormMarketDataDeleService.list(queryWrapper);
            if (CollUtil.isNotEmpty(deleList)) {
                //对账明细数据表区分未对账客户数据来源
                deleList.forEach(item -> item.setFromDele(1));
                CollUtil.addAll(list, deleList);
            }
        }

        if (CollUtil.isNotEmpty(list)) {
            Map<String, String> vkorgMap = acrcMdmService.queryVkorgMap();
            Map<String, String> buMap = acrcMdmService.queryBuMap();
            Map<String, String> kdgrpMap = acrcMdmService.queryKdgrpMap();
            list.forEach(item -> {
                item.setSalesOrgTxt(vkorgMap.get(item.getSalesOrg()));
                item.setBuTxt(buMap.get(item.getBu()));
                item.setSysTxt(kdgrpMap.get(item.getSysCode()));
                // 合并 deleteReason 和 mtchReasonTxt，两个字段互斥，其中一个为空则取另一个
                String deleteReason = item.getDeleteReason();
                String mtchReasonTxt = item.getMtchReasonTxt();
                if (StringUtils.isNotBlank(deleteReason)) {
                    item.setDeleteReason(deleteReason);
                } else if (StringUtils.isNotBlank(mtchReasonTxt)) {
                    item.setDeleteReason(mtchReasonTxt);
                } else {
                    item.setDeleteReason("");
                }
                String statusTxt = 1 == item.getFromDele() ? "标记删除" : "未对账";
                item.setAcctStatusTxt(statusTxt);
                BatchFormUtils.handleVoucherTypeTxt(item);
            });
        }

        return list;
    }

    /**
     * @MethodName: getSearchType
     * @Description: 获取查询类型
     * @Author: yangmingrui
     * @Date: 2025/5/19 17:37
     * @param: filter
     * @return: java.lang.String
     */
    private String getSearchType(Map<String, MultiVauleFilterVo> filter) {
        String searchType = StringUtils.EMPTY;
        if (filter.containsKey("isSubmit")) {
            MultiVauleFilterVo valueFilter = filter.get("isSubmit");
            if (ObjectUtil.isNotEmpty(valueFilter)) {
                String filterType = valueFilter.getFilterType();
                if (MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(filterType)) {
                    searchType = valueFilter.getFilterValues().getFirst().toString();
                }
            }
        }
        return searchType;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean markDeleRptCustData(String deleteReason, List<AcrcFormMarketDataDele> list) throws Exception {
        if (CollUtil.isNotEmpty(list)) {
            //设置删除人信息
            SysUser sysUser = acrcMdmService.queryCurrentUser();
            String epmId = ObjectUtil.isNotEmpty(sysUser) ? sysUser.getUserHrId() : StringUtils.EMPTY;
            list.forEach(item -> {
                item.setIsDelete(1);
                item.setDeleteBy(epmId);
                item.setDeleteReason(deleteReason);
                item.setDeleteTime(DateUtils.getTime());
            });
            //保存数据
            acrcFormMarketDataDeleService.coverMarketDataDele(list);
            //由于可能有未对账数据直接标记删除，所以需要更新对账标记
            IAcrcCustDataService custDataService = (IAcrcCustDataService) AopContext.currentProxy();
            custDataService.updateCustDataAcctFlag(false, BatchFormUtils.changeToMarketData(list));
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveUploadCustData(String batchNo, List<AcrcFormSettlementData> settlementDataList, List<AcrcFormDiscountFee> discountFeeList) {
        settlementDataList.forEach(item -> item.setBatchNo(batchNo));
        acrcFormSettlementDataService.saveBatch(settlementDataList);
        discountFeeList.forEach(item -> item.setBatchNo(batchNo));
        acrcFormDiscountFeeService.saveBatch(discountFeeList);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean delteCustDataByUuid(List<AcrcFormSettlementData> settlementDataList, List<AcrcFormDiscountFee> discountFeeList) {
        boolean rs1 = batchDeleteSettlementData(settlementDataList);
        boolean rs2 = batchDeleteDiscountFee(discountFeeList);
        return rs1 && rs2;
    }

    private boolean batchDeleteSettlementData(List<AcrcFormSettlementData> list) {
        if (CollUtil.isEmpty(list)) {
            return true;
        }

        List<String> uuids = list.stream().map(AcrcFormSettlementData::getUuid).collect(Collectors.toList());
        return ListUtil.partition(uuids, 1000).stream()
                .allMatch(batch -> acrcFormSettlementDataService.remove(
                        new LambdaQueryWrapper<AcrcFormSettlementData>().in(AcrcFormSettlementData::getUuid, batch)
                )); // 确保所有批次都成功
    }

    private boolean batchDeleteDiscountFee(List<AcrcFormDiscountFee> list) {
        if (CollUtil.isEmpty(list)) {
            return true;
        }

        List<String> uuids = list.stream().map(AcrcFormDiscountFee::getUuid).collect(Collectors.toList());
        return ListUtil.partition(uuids, 1000).stream()
                .allMatch(batch -> acrcFormDiscountFeeService.remove(
                        new LambdaQueryWrapper<AcrcFormDiscountFee>().in(AcrcFormDiscountFee::getUuid, batch)
                )); // 确保所有批次都成功
    }

    /**
     * @MethodName: transferMultiFilter
     * @Description: 查询条件转换
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:34
     * @param: filter
     * @return: java.util.Map<java.lang.String, com.ruoyi.common.core.domain.MultiVauleFilterVo>
     */
    private Map<String, MultiVauleFilterVo> transferMultiFilter(Map<String, MultiVauleFilterVo> filter) {
        // 防御性编程：处理 null 输入
        if (filter == null) {
            return Collections.emptyMap();
        }

        // 创建新 Map 并替换键名
        Map<String, MultiVauleFilterVo> renamedFilter = new HashMap<>(filter.size());
        filter.forEach((originalKey, value) -> {
            String newKey = KEY_MAPPING.getOrDefault(originalKey, originalKey);
            renamedFilter.put(newKey, value);
        });

        return renamedFilter;
    }
}
