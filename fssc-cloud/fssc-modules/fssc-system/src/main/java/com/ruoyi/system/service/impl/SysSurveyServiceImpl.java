package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.config.properties.SurveyProperties;
import com.ruoyi.system.domain.SysSurvey;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.service.ISysSurveyService;
import com.ruoyi.system.mapper.SysSurveyMapper;
import com.ruoyi.system.service.ISysUserService;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
* @author zhouming
* @description 针对表【sys_survey(问卷调查配置数据表)】的数据库操作Service实现
* @date 2024-11-06 17:45:32
*/
@Service
public class SysSurveyServiceImpl extends ServiceImpl<SysSurveyMapper, SysSurvey>
    implements ISysSurveyService {

    private final HttpMuleService httpMuleService;

    private final RedisService redisService;

    private final ISysUserService userService;

    private final SysSurveyMapper sysSurveyMapper;

    private final SurveyProperties surveyProperties;

    @Autowired
    public SysSurveyServiceImpl(HttpMuleService httpMuleService, RedisService redisService, ISysUserService userService, SysSurveyMapper sysSurveyMapper, SurveyProperties surveyProperties) {
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
        this.userService = userService;
        this.sysSurveyMapper = sysSurveyMapper;
        this.surveyProperties = surveyProperties;
    }
    /**
     * 查询问卷调查配置列表
     * @param survey 问卷调查配置
     * @return 问卷调查配置集合
     */
    @Override
    public List<SysSurvey> selectSurveyList(SysSurvey survey) {
        return list(
                new LambdaQueryWrapper<SysSurvey>()
                        .like(StringUtils.isNotBlank(survey.getSurveyTitle()), SysSurvey::getSurveyTitle, survey.getSurveyTitle())
                        .eq(StringUtils.isNotBlank(survey.getStatus()), SysSurvey::getStatus, survey.getStatus())
                        .ge(survey.getSurveyBegin() != null, SysSurvey::getSurveyBegin, survey.getSurveyBegin())
                        .le(survey.getSurveyEnd() != null, SysSurvey::getSurveyEnd, survey.getSurveyEnd())
        );
    }

    /**
     * 查询生效的问卷调查配置
     *
     * @return 问卷调查配置
     */
    @Override
    public SysSurvey selectSurvey() {
        LambdaQueryWrapper<SysSurvey> queryWrapper = new LambdaQueryWrapper<>();
        //根据businessId查询
        queryWrapper.eq(SysSurvey::getStatus, CommonConstants.YES_FLAG);
        queryWrapper.orderByDesc(SysSurvey::getCreateTime);
        //执行查询，并获取结果集中的第一个对象
        List<SysSurvey> sysSurveys = sysSurveyMapper.selectList(queryWrapper);
        if(CollUtil.isEmpty(sysSurveys)){
            return null;
        }

        return sysSurveys.getFirst();
    }

    @Override
    public SysSurvey getEffectiveSurvey() {
        SysSurvey survey = selectSurvey();
        //是否需要问卷调查
        boolean requiresSurvey = requiresSurvey(survey);
        if(!requiresSurvey){
            return null;
        }

        String adAccount = SecurityUtils.getUsername();
        //根据域账号获取部门
        String deptId = "";
        SysUser sysUser = userService.selectUserByUserName(adAccount);
        if(sysUser != null){
            deptId = sysUser.getDeptId();
        }

        Map<String, Object> paramMap = HashMap.newHashMap(2);
        paramMap.put("userId", adAccount);
        paramMap.put("orgId", deptId);
        //问卷调查填写地址
        String cfgKey = SystemParamEnum.SURVEY_URL_PREFIX.getParamCode();
        String urlPrefix = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
        survey.setSurveyUrl(HttpUtil.urlWithForm(urlPrefix, paramMap, StandardCharsets.UTF_8, false));
        return survey;
    }

    @Override
    public boolean requiresSurvey(SysSurvey survey) {
        //1、先检查是否是有效中的问卷
        if(survey == null){
            return false;
        }

        //不在有效期内
        Date surveyBegin = survey.getSurveyBegin();
        Date surveyEnd = survey.getSurveyEnd();
        boolean isInTimeRange = DateUtil.isIn(DateTime.now(), surveyBegin, surveyEnd);
        if(!isInTimeRange){
            return false;
        }

        //2、检查问卷系统是否已填写
        boolean fillResult = getSurveyFillResult();
        if(fillResult){
            return false;
        }

        return true;
    }

    @Override
    public boolean getSurveyFillResult() {
        String adAccount = SecurityUtils.getUsername();
        String cacheKey = CacheConstants.AD_SURVEY_RESULT + adAccount;
        //先从缓存取token信息，没有再调用企业微信接口
        String surveyResult = redisService.getCacheObject(cacheKey);
        if (CommonConstants.YES_FLAG.equals(surveyResult)) {
            return true;
        }

        String timestamp = createTimestamp();
        String nonce = createNonceStr();
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put("nonce", nonce);
        header.put("sign", createSignStr(surveyProperties.getSecret(), nonce, timestamp));
        header.put("timestamp", timestamp);
        try {
            //问卷调查填写接口地址
            String resultUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.SURVEY_RESULT_URL.getParamCode());
            String url = String.format(resultUrl, adAccount);
            String respStr = httpMuleService.doGet(url, header, "问卷调查填写结果", InterfaceType.SURVEY);
            //解析返回消息
            R<Boolean> surveyResp = JSONUtil.toBean(respStr, JSONConfig.create().setIgnoreCase(true), R.class);
            if(Constants.SUCCESS == surveyResp.getCode() && surveyResp.getData()){
                surveyResult = CommonConstants.YES_FLAG;
            }else {
                surveyResult = CommonConstants.NO_FLAG;
            }

            //超时时间
            redisService.setCacheObject(cacheKey, surveyResult,
                    surveyProperties.getResultExpire(),
                    TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("getSurveyFillResult error: ", e);
        }

        return CommonConstants.YES_FLAG.equals(surveyResult);
    }

    private String createSignStr(String securityCode, String nonce, String timestamp) {
        StringJoiner signJoiner = new StringJoiner("");
        signJoiner.add(securityCode);
        signJoiner.add(timestamp);
        signJoiner.add(nonce);
        return DigestUtils.md5Hex(signJoiner.toString());
    }

    private String createNonceStr() {
        return String.format("%04d", new Random().nextInt (9999));
    }

    private String createTimestamp() {
        return Long.toString(System.currentTimeMillis()/1000);
    }

}




