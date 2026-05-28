package cn.wilmar.acrc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.constant.SapSoInvoiceConstant;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceInputDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.service.IExternalInterfaceService;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Description: 外部接口服务实现类
 * @Author: xinpu
 * @Date: 2024-04-07 18:53
 * @Version: v1.0
 **/
@Service
@Slf4j
public class ExternalInterfaceServiceImpl implements IExternalInterfaceService {
    private final RedisService redisService;
    private final HttpMuleService muleService;
    private final HttpMuleService httpMuleService;

    @Autowired
    public ExternalInterfaceServiceImpl(RedisService redisService,
                                        HttpMuleService muleService,
                                        HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.muleService = muleService;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public R createYhso(String jsonBody) {
        return Optional.ofNullable(getUrl(DictConstant.URL_CREATE_LOANORDER))
                .map(url -> {
                    //请求头
                    Map<String, String> header = getToSapHeader();
                    // 设置头部信息
                    header.put(MuleHeaderContants.SERVICE_NAME, SapSoInvoiceConstant.SERVICE_NAME_LOANORDER);
                    header.put(MuleHeaderContants.BIZ_EVENT, SapSoInvoiceConstant.BIZ_EVENT_LOANORDER);
                    String doPost = muleService.doPost(url, jsonBody, header, "推送SAP借贷项", InterfaceType.SAP_SO);
                    // 解析返回消息
                    try {
                        if (ObjectUtil.equals(SapSoInvoiceConstant.CALLBACK_STATUS_SO_LOANORDER,
                                JSONUtil.parse(doPost).getByPath("ET_RETURN[0].TYPE"))) {
                            return R.ok();
                        } else {
                            return R.fail("推送SAP创建借贷项凭证号失败！");
                        }
                    } catch (Exception e) {
                        log.error("解析推送SAP创建借贷项凭证号接口返回消息失败！", e);
                        return R.fail("解析推送SAP创建借贷项凭证号接口返回消息失败！");
                    }
                })
                .orElse(R.fail(MessageUtil.getMessageParam(MessageConstant.MULE_ERROR_INTERFACE_URL, DictConstant.URL_CREATE_YH_SO)));
    }

    @Override
    public R createYhInvoice(String jsonBody) {
        return Optional.ofNullable(getUrl(DictConstant.URL_CREATE_YH_INVOICE))
                .map(url -> {
                    //请求头
                    Map<String, String> header = getToSapHeader();
                    // 设置头部信息
                    header.put(MuleHeaderContants.SERVICE_NAME, SapSoInvoiceConstant.SERVICE_NAME_INVOICE);
                    header.put(MuleHeaderContants.BIZ_EVENT, SapSoInvoiceConstant.BIZ_EVENT_INVOICE);
                    // 调用
                    String doPost = muleService.doPost(url, jsonBody, header, "推送SAP-VF01发票", InterfaceType.SAP_VF01_INVOICE);
                    // 解析返回消息格式
                    try {
                        if (ObjectUtil.equals(SapSoInvoiceConstant.CALLBACK_STATUS_INVOICE_SUCCESS,
                                JSONUtil.parse(doPost).getByPath(SapSoInvoiceConstant.CALLBACK_RETURN_FIELD).toString())) {
                            return R.ok();
                        } else {
                            return R.fail("推送SAP创建vf01系统发票失败！");
                        }
                    } catch (Exception e) {
                        log.error("解析推送SAP创建vf01系统发票接口返回消息失败！", e);
                        return R.fail("解析推送SAP创建vf01系统发票接口返回消息失败！");
                    }
                })
                .orElse(R.fail(MessageUtil.getMessageParam(MessageConstant.MULE_ERROR_INTERFACE_URL, DictConstant.URL_CREATE_YH_INVOICE)));
    }

    @Override
    public List<LoanInvoiceOutputDetailDTO> queryLoanInvoiceData(LoanInvoiceInputDTO input) {
        List<LoanInvoiceOutputDetailDTO> list = new ArrayList<>();
        //设置请求header
        Map<String, String> headers = new HashMap<>();
        String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_LOAN_INVOICE);
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.LOAN_SYSTEM_INVOICE.getServiceName());
        headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        //调用接口
        String jsonStr = JSONUtil.toJsonStr(input);
//        log.info("调用借贷项发票查询接口，请求参数：{}", jsonStr);
        String rs = httpMuleService.doPost(
                uri, jsonStr, headers, MuleServiceNameAcrcEnum.LOAN_SYSTEM_INVOICE.getServiceDescription(), InterfaceType.SAP_MDM);
//        log.info("调用借贷项发票查询接口，返回结果：{}", rs);
        //执行结果判断
        if (StringUtils.isNotEmpty(rs)) {
            JSONObject jsonObject = JSONUtil.parseObj(rs, JSONConfig.create().setIgnoreCase(true));
            LoanInvoiceOutputDTO response = jsonObject.toBean(LoanInvoiceOutputDTO.class);
            if (ObjectUtil.isNotEmpty(response)) {
                list = response.getList();
            }
        }
        return list;
    }

    /**
     * @Description 获取推送SAP接口表头
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @Author xinpu
     * @Date 2024-04-14 13:34
     */
    private Map<String, String> getToSapHeader() {
        //请求头
        Map<String, String> header = new HashMap<>();
        // 设置头部信息
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        return header;
    }

    /**
     * @Description 从系统配置中获取mule接口地址
     * @param key 系统配置key
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-04-14 13:33
     */
    private String getUrl(String key) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + key);
        if (StringUtils.isEmpty(url)) {
            return null;
        }
        return url;
    }
}