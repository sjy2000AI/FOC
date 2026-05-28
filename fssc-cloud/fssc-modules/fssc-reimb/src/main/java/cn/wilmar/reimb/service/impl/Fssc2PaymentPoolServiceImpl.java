package cn.wilmar.reimb.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.*;
import cn.wilmar.reimb.domain.vo.*;
import cn.wilmar.reimb.service.IFssc2PaymentPoolService;
import com.ruoyi.common.core.config.fssc2.Fssc2AuthProperties;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.Fssc2Constant;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 构建FSSC2.0的待办详情界面url
 * @date 2024/9/9 17:45
 */
@Service
@Slf4j
public class Fssc2PaymentPoolServiceImpl implements IFssc2PaymentPoolService {

    private final RedisService redisService;

    private final Fssc2AuthProperties fssc2AuthProperties;

    private final HttpMuleService httpMuleService;

    @Autowired
    public Fssc2PaymentPoolServiceImpl(RedisService redisService, Fssc2AuthProperties fssc2AuthProperties, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.fssc2AuthProperties = fssc2AuthProperties;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 查询财务经理待支付任务池
     *
     * @param filterVo 待支付任务池查询参数
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public List<PaymentPoolVo> getManagerPool(PaymentPoolFilterVo filterVo, Integer searchType) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        //默认返回结果, code赋值fssc2定义的code
        R<List<PaymentPoolVo>> payPoolResp = R.fail();
        payPoolResp.setCode(Fssc2Constant.FAIL);
        try {
            //当前用户
            String adAccount = SecurityUtils.getUsername();
            String fullUrl = String.format(url, adAccount, searchType);
            //参数
            String requestJson = JSONUtil.toJsonStr(filterVo);
            String respEntity = httpMuleService.doPost(fullUrl, requestJson, header, "FSSC2查询财务经理待支付任务池", InterfaceType.FSSC2_SERVICE);
            //返回
            payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        } catch (Exception e) {
            log.error("查询FSSC2查询财务经理待支付任务池异常，", e);
        }

        if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode()) || CollUtil.isEmpty(payPoolResp.getData())) {
            return new ArrayList<>();
        }

        return payPoolResp.getData();
    }

    /**
     * 财务经理修改付款日期
     *
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public boolean managerModifyPaymentDate(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MODIFY_DATE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2财务经理修改付款日期", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<PaymentPoolVo>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                throw new ServiceException(payPoolResp.getMsg());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理修改付款日期异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return true;
    }

    /**
     * 财务经理修改付款方式
     *
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public boolean managerModifyPaymentType(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MODIFY_PAYMENT_TYPE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2财务经理修改付款方式", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<PaymentPoolVo>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                throw new ServiceException(payPoolResp.getMsg());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理修改付款方式异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return true;
    }

    /**
     * 查询待支付任务池支付方式
     *
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public List<MasterData> getPaymentMethod() {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_PAYMENT_METHOD_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        //默认返回结果, code赋值fssc2定义的code
        R<List<MasterData>> payPoolResp = R.fail();
        payPoolResp.setCode(Fssc2Constant.FAIL);
        try {
            String respEntity = httpMuleService.doGet(url, header, "查询FSSC2待支付任务池支付方式", InterfaceType.FSSC2_SERVICE);
            //返回
            payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        } catch (Exception e) {
            log.error("查询FSSC2待支付任务池支付方式异常，", e);
        }

        if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode()) || CollUtil.isEmpty(payPoolResp.getData())) {
            return new ArrayList<>();
        }

        return payPoolResp.getData();
    }

    /**
     * 查询待支付任务池公司列表
     *
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public List<CompanyInfoVo> getBukrs() {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_BUKRS_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        //默认返回结果, code赋值fssc2定义的code
        R<List<CompanyInfoVo>> payPoolResp = R.fail();
        payPoolResp.setCode(Fssc2Constant.FAIL);
        try {
            //当前用户
            String adAccount = SecurityUtils.getUsername();
            String fullUrl = String.format(url, adAccount);
            String respEntity = httpMuleService.doGet(fullUrl, header, "查询FSSC2待支付任务池公司列表", InterfaceType.FSSC2_SERVICE);
            //返回
            payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        } catch (Exception e) {
            log.error("查询FSSC2待支付任务池公司列表，", e);
        }

        if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode()) || CollUtil.isEmpty(payPoolResp.getData())) {
            return new ArrayList<>();
        }

        return payPoolResp.getData();
    }

    /**
     * 财务经理审核通过
     *
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public R<List<String>> managerApprove(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_APPROVE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2财务经理审核通过", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<String>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                return R.fail(payPoolResp.getData());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理审核通过异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return R.ok();
    }

    /**
     * 财务经理取消审核
     *
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public R<List<String>> managerCancelApprove(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_CANCEL_APPROVE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2财务经理取消审核", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<String>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                return R.fail(payPoolResp.getData());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理取消审核异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return R.ok();
    }

    /**
     * 财务经理冻结
     *
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public R<List<String>> managerFreeze(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_FREEZE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(url, requestJson, header, "FSSC2财务经理冻结", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<String>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                return R.fail(payPoolResp.getData());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理冻结异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return R.ok();
    }

    /**
     * 财务经理查询余额
     *
     * @param optPoolList 操作的行项目
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public MultiBalanceResultVo managerBalance(List<PaymentPoolVo> optPoolList) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_APPROVED_BALANCE_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //当前用户
            String adAccount = SecurityUtils.getUsername();
            String fullUrl = String.format(url, adAccount);
            //参数
            String requestJson = JSONUtil.toJsonStr(optPoolList);
            String respBody = httpMuleService.doPost(fullUrl, requestJson, header, "FSSC2财务经理查询余额", InterfaceType.FSSC2_SERVICE);
            //返回
            return JSONUtil.toBean(respBody, JSONConfig.create().setIgnoreCase(true), MultiBalanceResultVo.class);
        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理查询余额异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }
    }

    /**
     * 财务经理提交出纳
     *
     * @param modifyPoolVo 操作的行项目
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    @Override
    public R<List<String>> managerSubmitToCashier(PaymentPoolModifyVo modifyPoolVo) {
        //接口地址
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_PAY_MANAGER_SUBMIT_CASHIER_URL);
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", fssc2AuthProperties.getAuthorization());
        try {
            //当前用户
            String adAccount = SecurityUtils.getUsername();
            String fullUrl = String.format(url, adAccount);
            //参数
            modifyPoolVo.setOptPoolInfo(initModifyOptVo(modifyPoolVo.getOptPoolInfo()));
            String requestJson = JSONUtil.toJsonStr(modifyPoolVo);
            String respEntity = httpMuleService.doPost(fullUrl, requestJson, header, "FSSC2财务经理提交出纳", InterfaceType.FSSC2_SERVICE);
            //返回结果, code赋值fssc2定义的code
            R<List<String>> payPoolResp = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
            if (!Fssc2Constant.SUCCESS.equals(payPoolResp.getCode())) {
                return R.fail(payPoolResp.getData());
            }

        } catch (Exception e) {
            String errorMsg = "FSSC2财务经理提交出纳异常";
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        return R.ok();
    }

    private PaymentPoolOptVo initModifyOptVo(PaymentPoolOptVo optVo){
        if(optVo == null){
            optVo = new PaymentPoolOptVo();
        }

        optVo.setModifiedBy(SecurityUtils.getUsername());
        optVo.setModifiedAt(DateUtil.now());
        return optVo;
    }

}
