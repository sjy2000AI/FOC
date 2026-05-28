package cn.wilmar.invoice.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.BatchQueryReq;
import cn.wilmar.invoice.dto.base.BatchQueryRes;
import cn.wilmar.invoice.dto.base.RequestHeader;
import cn.wilmar.invoice.dto.base.Result;
import cn.wilmar.invoice.properties.InvoiceProperties;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class InvoicePlateFormServiceImpl implements IInvoicePlateFormService {
    /**
     * mule服务
     */
    private final HttpMuleService httpMuleService;
    /**
     * json转换
     */
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    /**
     * 开票头属性
     */
    private final InvoiceProperties invoiceProperties;

    @Autowired
    public InvoicePlateFormServiceImpl(HttpMuleService httpMuleService, InvoiceProperties invoiceProperties) {
        this.httpMuleService = httpMuleService;
        this.invoiceProperties = invoiceProperties;
    }

    /**
     * @see #batchQueryPostSourceOrder(BatchQueryReq)
     */
    @Override
    public BatchQueryRes<PostSourceOrderRes> batchQueryPostSourceOrder(BatchQueryReq request) {
        try {
//            RequestHeader header = this.buildRequestHeader();
//            header.setAction(invoiceProperties.getInterfaceInfo().getBatchQueryPostSourceOrder());
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getBatchQueryPostSourceOrder(),
                    JSONUtil.toJsonStr(request), headers, "贴源单批量主信息查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<BatchQueryRes<PostSourceOrderRes>> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21042-贴源单批量主信息查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21042-贴源单批量主信息查询错误");
                }
            } else {
                throw new ServiceException("YL21042-贴源单批量主信息查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("批量查询物流单出现异常！{}", e.toString());
            throw new ServiceException("批量查询物流单出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #queryPostSourceOrder(PostSourceOrderReq)
     */
    @Override
    public PostSourceOrderRes queryPostSourceOrder(PostSourceOrderReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            request.setTenantCode(header.getTenantCode());
            header.setAction(invoiceProperties.getInterfaceInfo().getQueryPostSourceOrder());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doGet(invoiceProperties.getInterfaceInfo().getQueryPostSourceOrder(),
                    JSONUtil.toBean(JSONUtil.toJsonStr(request), Map.class), headers, "贴源单单张查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<PostSourceOrderRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21041-贴源单单张查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21041-贴源单单张查询错误");
                }
            } else {
                throw new ServiceException("YL21041-贴源单单张查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("贴源单单张查询出现异常！{}", e.toString());
            throw new ServiceException("贴源单单张查询出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #batchQueryPostSourceOrderDetail(PostSourceOrderReq)
     */
    @Override
    public List<PostSourceOrderRes> batchQueryPostSourceOrderDetail(PostSourceOrderReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            request.setTenantCode(header.getTenantCode());
            header.setAction(invoiceProperties.getInterfaceInfo().getBatchQueryPostSourceOrderDetail());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getBatchQueryPostSourceOrderDetail(),
                    JSONUtil.toJsonStr(request), headers, "贴源单明细批量查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<List<PostSourceOrderRes>> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("贴源单明细批量查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("贴源单明细批量查询错误");
                }
            } else {
                throw new ServiceException("贴源单明细批量查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("贴源单明细批量查询出现异常！{}", e.toString());
            throw new ServiceException("贴源单明细批量查询出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #uploadPostSourceOrder(PostSourceOrderUploadReq)
     */
    @Override
    public PostSourceOrderUploadRes uploadPostSourceOrder(PostSourceOrderUploadReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getUploadPostSourceOrder());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getUploadPostSourceOrder(),
                    JSONUtil.toJsonStr(request), headers, "贴源单上传（异步）", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<PostSourceOrderUploadRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21040-贴源单上传（异步）错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21040-贴源单上传（异步）错误");
                }
            } else {
                throw new ServiceException("YL21040-贴源单上传（异步）返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21040-贴源单上传（异步）出现异常！{}", e.toString());
            throw new ServiceException("YL21040-贴源单上传（异步）出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #updatePostSourceOrder(PostSourceOrderUpdateReq, String)
     */
    @Override
    public void updatePostSourceOrder(PostSourceOrderUpdateReq request, String businessId) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getUpdatePostSourceOrder());
            header.setSerialNo(businessId);*/
            request.setSerialNo(businessId);
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getUpdatePostSourceOrder(),
                    JSONUtil.toJsonStr(request), headers, "贴源单主信息修改", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<PostSourceOrderUploadRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (!result.isSuccess()) {
                        throw new ServiceException("YL21045-贴源单主信息修改错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21045-贴源单主信息修改错误");
                }
            } else {
                throw new ServiceException("YL21045-贴源单主信息修改返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21045-贴源单主信息修改出现异常！{}", e.toString());
            throw new ServiceException("YL21045-贴源单主信息修改出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #batchQueryBizOrder(BatchQueryReq)
     */
    @Override
    public BatchQueryRes<BizOrderRes> batchQueryBizOrder(BatchQueryReq request) {
        try {
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getBatchQueryBizOrder());*/
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getBatchQueryBizOrder(),
                    JSONUtil.toJsonStr(request), headers, "业务单批量主信息查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<BatchQueryRes<BizOrderRes>> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21019-业务单批量主信息查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21019-业务单批量主信息查询错误");
                }
            } else {
                throw new ServiceException("YL21019-业务单批量主信息查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("批量查询业务单出现异常！{}", e.toString());
            throw new ServiceException("批量查询业务单出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #updateBizOrder(BizOrderUpdateReq, String)
     */
    @Override
    public BizOrderUpdateRes updateBizOrder(BizOrderUpdateReq request, String businessId) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getUpdateBizOrder());
            header.setSerialNo(businessId);*/
            request.setSerialNo(businessId);
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getUpdateBizOrder(),
                    JSONUtil.toJsonStr(request), headers, "业务单主信息修改", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<BizOrderUpdateRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21004-业务单主信息修改错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21004-业务单主信息修改错误");
                }
            } else {
                throw new ServiceException("YL21004-业务单主信息修改返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21004-业务单主信息修改出现异常！{}", e.toString());
            throw new ServiceException("YL21004-业务单主信息修改出现异常！" + e.getMessage());
        }
    }

    @Override
    public Object uploadBizOrder(BizOrderUploadReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getUploadBizOrder());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request), header.toMap(), "业务单上传", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<Object> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21001-业务单上传错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21001-业务单上传错误");
                }
            } else {
                throw new ServiceException("YL21001-业务单上传返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21001-业务单上传出现异常！{}", e.toString());
            throw new ServiceException("YL21001-业务单上传出现异常！" + e.getMessage());
        }
    }

    @Override
    public Object cancelBizOrder(BizOrderCancelReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getCancelBizOrder());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request), header.toMap(), "业务单作废", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<Object> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21003-业务单作废错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21003-业务单作废错误");
                }
            } else {
                throw new ServiceException("YL21003-业务单作废返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21003-业务单作废出现异常！{}", e.toString());
            throw new ServiceException("YL21003-业务单作废出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #bizOrderRelRedConfirmOrder(BizOrderRelRedConfirmOrderReq)
     */
    @Override
    public BizOrderRelRedConfirmOrderRes bizOrderRelRedConfirmOrder(BizOrderRelRedConfirmOrderReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getBizOrderRelRedConfirmOrder());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request), header.toMap(), "业务单关联红字确认单", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<BizOrderRelRedConfirmOrderRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21030-业务单关联红字确认单错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21030-业务单关联红字确认单错误");
                }
            } else {
                throw new ServiceException("YL21030-业务单关联红字确认单返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21030-业务单关联红字确认单出现异常！{}", e.toString());
            throw new ServiceException("YL21030-业务单关联红字确认单出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #queryBizOrder(BizOrderReq)
     */
    @Override
    public BizOrderRes queryBizOrder(BizOrderReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getQueryBizOrder());
            String response = httpMuleService.doGet(invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request), header.toMap(), "业务单单张查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<BizOrderRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21005-业务单单张查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21005-业务单单张查询错误");
                }
            } else {
                throw new ServiceException("YL21005-业务单单张查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("业务单单张查询出现异常！{}", e.toString());
            throw new ServiceException("业务单单张查询出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #getInvoiceToken(InvoiceTokenReq)
     */
    @Override
    public InvoiceTokenRes getInvoiceToken(InvoiceTokenReq request) {
        try {

            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getInvoiceToken(),
                    JSONUtil.toJsonStr(request), headers, "获取人员token", InterfaceType.SDIS2);
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getInvoiceToken());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(), JSONUtil.toJsonStr(request), header.toMap(), "获取人员token", InterfaceType.GET_INVOICE_TOKEN);*/
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<InvoiceTokenRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL22004-获取人员token-sso错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL22004-获取人员token-sso错误");
                }
            } else {
                throw new ServiceException("YL22004-获取人员token-sso返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL22004-获取人员token-sso出现异常！{}", e.toString());
            throw new ServiceException("YL22004-获取人员token-sso出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #redConfirmOrderApply(RedConfirmOrderApplyReq)
     */
    @Override
    public RedConfirmOrderApplyRes redConfirmOrderApply(RedConfirmOrderApplyReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getConfirmOrderApply());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getConfirmOrderApply(),
                    JSONUtil.toJsonStr(request), headers, "红字确认单申请", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<RedConfirmOrderApplyRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL10031-红字确认单申请错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL10031-红字确认单申请错误");
                }
            } else {
                throw new ServiceException("YL10031-红字确认单申请返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL10031-红字确认单申请出现异常！{}", e.toString());
            throw new ServiceException("YL10031-红字确认单申请出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #redConfirmOrderOpr(RedConfirmOrderReq)
     */
    @Override
    public RedConfirmOrderRes redConfirmOrderOpr(RedConfirmOrderReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getConfirmOrderOperation());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(), JSONUtil.toJsonStr(request),
                    header.toMap(), "红字确认单操作", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<RedConfirmOrderRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL10034-红字确认单操作错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL10034-红字确认单操作错误");
                }
            } else {
                throw new ServiceException("YL10034-红字确认单操作返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL10034-红字确认单操作出现异常！{}", e.toString());
            throw new ServiceException("YL10034-红字确认单操作出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #batchQueryConfirmOrder(BatchQueryReq)
     */
    @Override
    public BatchQueryRes batchQueryConfirmOrder(BatchQueryReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getBatchQueryConfirmOrder());
            String response = httpMuleService.doPost(invoiceProperties.getHead().getUrl(), JSONUtil.toJsonStr(request),
                    header.toMap(), "红字确认单批量查询", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<BatchQueryRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL10038-红字确认单批量查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL10038-红字确认单批量查询错误");
                }
            } else {
                throw new ServiceException("YL10038-红字确认单批量查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL10038-红字确认单批量查询出现异常！{}", e.toString());
            throw new ServiceException("YL10038-红字确认单批量查询出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #invoiceInstructionApply(InvoicingInstructionApplyReq)
     */
    @Override
    public InvoicingInstructionApplyRes invoiceInstructionApply(InvoicingInstructionApplyReq request) {
        try {
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);

            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getInvoiceInstructionApply());*/
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getInvoiceInstructionApply(),
                    JSONUtil.toJsonStr(request), headers, "开票指令申请", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<InvoicingInstructionApplyRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL21043-开票指令申请错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL21043-开票指令申请错误");
                }
            } else {
                throw new ServiceException("YL21043-开票指令申请返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21043-开票指令申请出现异常！{}", e.toString());
            throw new ServiceException("YL21043-开票指令申请出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #integrationInvoiceInstructionApply(InvoicingInstructionApplyReq, String)
     */
    @Override
    public InvoicingInstructionApplyRes integrationInvoiceInstructionApply(InvoicingInstructionApplyReq request, String businessId) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getIntegrationInvoiceInstructionApply());
            header.setSerialNo(businessId);*/
            request.setSerialNo(businessId);
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getIntegrationInvoiceInstructionApply(),
                    JSONUtil.toJsonStr(request), headers, "集成开票指令申请", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<InvoicingInstructionApplyRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("JC0013-集成开票指令申请错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("JC0013-集成开票指令申请错误");
                }
            } else {
                throw new ServiceException("JC0013-集成开票指令申请返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("JC0013-集成开票指令申请出现异常！{}", e.toString());
            throw new ServiceException("JC0013-集成开票指令申请出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #getRedLetterPdf(RedLetterPdfReq)
     */
    @Override
    public RedLetterPdfRes getRedLetterPdf(RedLetterPdfReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getRedLetterPdf());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getRedLetterPdf(),
                    JSONUtil.toJsonStr(request), headers, "红字信息表生成PDF", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<RedLetterPdfRes> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("YL10037-红字信息表生成PDF错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("YL10037-红字信息表生成PDF错误");
                }
            } else {
                throw new ServiceException("YL10037-红字信息表生成PDF返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL10037-红字信息表生成PDF出现异常！{}", e.toString());
            throw new ServiceException("YL10037-红字信息表生成PDF出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #createInvoiceRule(InvoiceRuleReq)
     */
    @Override
    public void createInvoiceRule(InvoiceRuleReq request) {
        try {
            /*RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getCreateInvoiceRule());*/
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            String response = httpMuleService.doPost(invoiceProperties.getInterfaceInfo().getCreateInvoiceRule(),
                    JSONUtil.toJsonStr(request), headers, "开票规则新增", InterfaceType.SDIS2);
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<Object> result = objectMapper.readValue(response, new TypeReference<>() {
                });
                if (null != result) {
                    if (!result.isSuccess()) {
                        throw new ServiceException("JC00010-开票规则新增错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("JC00010-开票规则新增错误");
                }
            } else {
                throw new ServiceException("JC00010-开票规则新增返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("JC00010-开票规则新增出现异常！{}", e.toString());
            throw new ServiceException("JC00010-开票规则新增出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #querySellerUnifiedRule(InvoiceRuleQueryReq)
     */
    @Override
    public InvoiceRuleQueryRes querySellerUnifiedRule(InvoiceRuleQueryReq request) {
        try {
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            headers.put(MuleHeaderContants.SERVICE_NAME, InterfaceType.QUERY_SELLER_UNIFIED_RULE.getCode());
            String url = invoiceProperties.getInterfaceInfo().getQuerySellerUnifiedRule();

//            RequestHeader headers = this.buildRequestHeader();
//            headers.setAction("E301A56694499A36FCE4129B3BBB01FF");
//            String url = invoiceProperties.getHead().getUrl();

            String response = httpMuleService.doPost(
                    url,
                    JSONUtil.toJsonStr(request),
                    headers,
                    InterfaceType.QUERY_SELLER_UNIFIED_RULE.getName(),
                    InterfaceType.SDIS2
            );
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<InvoiceRuleQueryRes> result = JSONUtil.toBean(
                        response,
                        new cn.hutool.core.lang.TypeReference<Result<InvoiceRuleQueryRes>>() {
                        },
                        false
                );
                if (null != result) {
                    if (result.isSuccess()) {
                        return result.getResult();
                    } else {
                        throw new ServiceException("5.43-销项统一规则查询错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("5.43-销项统一规则查询错误");
                }
            } else {
                throw new ServiceException("5.43-销项统一规则查询返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("5.43-销项统一规则查询出现异常！{}", e.toString());
            throw new ServiceException("5.43-销项统一规则查询出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #changeSellerUnifiedRuleStatus(InvoiceRuleStatusChangeReq)
     */
    @Override
    public boolean changeSellerUnifiedRuleStatus(InvoiceRuleStatusChangeReq request) {
        try {
            Map<String, String> headers = buildMuleRequestHeader();
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SDIS2);
            headers.put(MuleHeaderContants.SERVICE_NAME, InterfaceType.CHANGE_SELLER_UNIFIED_RULE_STATUS.getCode());
            String url = invoiceProperties.getInterfaceInfo().getChangeSellerUnifiedRuleStatus();

//            RequestHeader headers = this.buildRequestHeader();
//            headers.setAction("ECE6994FC53A4CB1C9C66B201B2AD23C");
//            String url = invoiceProperties.getHead().getUrl();

            String response = httpMuleService.doPost(
                    url,
                    JSONUtil.toJsonStr(request),
                    headers,
                    InterfaceType.CHANGE_SELLER_UNIFIED_RULE_STATUS.getName(),
                    InterfaceType.SDIS2
            );
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", headers.get(MuleHeaderContants.TRANS_ID), response);
                Result<Object> result = JSONUtil.toBean(
                        response,
                        new cn.hutool.core.lang.TypeReference<Result<Object>>() {
                        },
                        false
                );
                if (null != result) {
                    if (result.isSuccess()) {
                        return true;
                    } else {
                        throw new ServiceException("5.44-销项统一规则启用/停用变更错误:" + result.getMessage());
                    }
                } else {
                    throw new ServiceException("5.44-销项统一规则启用/停用变更错误");
                }
            } else {
                throw new ServiceException("5.44-销项统一规则启用/停用变更返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("5.44-销项统一规则启用/停用变更出现异常！{}", e.toString());
            throw new ServiceException("5.44-销项统一规则启用/停用变更出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #invoiceRedReversal(RedReverseApplyReq)
     */
    @Override
    public boolean invoiceRedReversal(RedReverseApplyReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getInvoiceRedReversal());
            String response = httpMuleService.doPost(
                    invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request),
                    header.toMap(),
                    "发票红冲",
                    InterfaceType.SDIS2
            );
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<Object> result = JSONUtil.toBean(
                        response,
                        new cn.hutool.core.lang.TypeReference<Result<Object>>() {
                        },
                        false
                );
                if (null != result) {
                    if (result.isSuccess()) {
                        return true;
                    } else {
                        throw new ServiceException("YL10006-发票红冲错误:" + result);
                    }
                } else {
                    throw new ServiceException("YL10006-发票红冲错误");
                }
            } else {
                throw new ServiceException("YL10006-发票红冲返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL10006-发票红冲出现异常！{}", e.toString());
            throw new ServiceException("YL10006-发票红冲出现异常！" + e.getMessage());
        }
    }

    /**
     * @see #invoiceRedReversal(RedReverseApplyReq)
     */
    @Override
    public boolean updateInvoiceStatus(InvoiceStatusReq request) {
        try {
            RequestHeader header = this.buildRequestHeader();
            header.setAction(invoiceProperties.getInterfaceInfo().getInvoiceRedReversal());
            String response = httpMuleService.doPost(
                    invoiceProperties.getHead().getUrl(),
                    JSONUtil.toJsonStr(request),
                    header.toMap(),
                    "发票红冲",
                    InterfaceType.SDIS2
            );
            if (StringUtils.isNotEmpty(response)) {
                log.info("请求流水号：{}调用接口返回结果：{}", header.getSerialNo(), response);
                Result<Object> result = JSONUtil.toBean(
                        response,
                        new cn.hutool.core.lang.TypeReference<Result<Object>>() {
                        },
                        false
                );
                if (null != result) {
                    if (result.isSuccess()) {
                        return true;
                    } else {
                        throw new ServiceException("YL21057-贴源单明细开票状态修改错误:" + result);
                    }
                } else {
                    throw new ServiceException("YL21057-贴源单明细开票状态修改错误");
                }
            } else {
                throw new ServiceException("YL21057-贴源单明细开票状态修改返回结果为空");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("YL21057-贴源单明细开票状态修改出现异常！{}", e.toString());
            throw new ServiceException("YL21057-贴源单明细开票状态修改出现异常！" + e.getMessage());
        }
    }

    /**
     * 构建请求头信息
     *
     * @return 请求头信息
     */
    private RequestHeader buildRequestHeader() {
        RequestHeader requestHeader = new RequestHeader();
        String serialNo = IdUtil.fastUUID();
        requestHeader.setSerialNo(serialNo);
        requestHeader.setTenantCode(invoiceProperties.getHead().getTenantCode());
        requestHeader.setAuthentication(invoiceProperties.getHead().getAuthentication());
        requestHeader.setUiaSign(invoiceProperties.getHead().getUiaSign());
        return requestHeader;
    }

    private Map<String, String> buildMuleRequestHeader(){
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        //其他参数在具体接口中赋值
        return headers;
    }
}
