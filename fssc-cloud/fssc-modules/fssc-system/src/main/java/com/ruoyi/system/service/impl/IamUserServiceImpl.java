package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.constant.IamConstants;
import com.ruoyi.system.domain.IamSyncData;
import com.ruoyi.system.domain.IamUser;
import com.ruoyi.system.domain.IamUserAttribute;
import com.ruoyi.system.domain.SysUserIamMapping;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.SysUserPostMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import com.ruoyi.system.service.IIamUserService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.SysUserIamMappingService;
import com.ruoyi.system.util.iam.MD5Util;
import com.ruoyi.system.util.iam.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoum
 * @version 1.0
 * @description Iam Service
 * @date 2024年8月2日 15:28
 */
@Slf4j
@Service
public class IamUserServiceImpl implements IIamUserService {

    @Value("${iam.appSecret}")
    private String appSecret;

    private final ISysUserService sysUserService;

    private final SysUserIamMappingService userIamMappingService;

    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    private final SysUserRoleMapper userRoleMapper;

    private final SysUserPostMapper userPostMapper;

    @Autowired
    public IamUserServiceImpl(ISysUserService sysUserService, SysUserIamMappingService userIamMappingService, RedisService redisService, HttpMuleService httpMuleService, SysUserRoleMapper userRoleMapper, SysUserPostMapper userPostMapper){
        this.sysUserService = sysUserService;
        this.userIamMappingService = userIamMappingService;
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
        this.userRoleMapper = userRoleMapper;
        this.userPostMapper = userPostMapper;
    }

    /**
     * IAM推送的用户
     * @param encryptBody 加密的用户数据
     * @return boolean
     * @author zhouming
     * @date 2024年8月2日 16:03
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public R<IamSyncData> receiveIamUserData(String encryptBody) {
        boolean syncResult = true;
        try {
            String md5Secret = MD5Util.getMd5String(appSecret);
            //解密
            String decryptBody = SecurityUtil.decryptAES(encryptBody, md5Secret);
            log.info("接收IAM推送的账号信息解密数据, {}", decryptBody);
            IamSyncData iamSyncData = JSONUtil.toBean(decryptBody, IamSyncData.class);
            List<IamUser> iamUsers = JSONUtil.toList(iamSyncData.getSyncData(), IamUser.class);
            if(CollUtil.isEmpty(iamUsers)){
                return R.ok();
            }

            List<SysUser> sysUsers = new ArrayList<>();
            //禁用用户需删除角色、岗位信息
            List<String> disableAds = new ArrayList<>();
            //获取SAP&EPM映射的员工号(先上EPM在上SAP HR, IAM使用SAP员工号)
            Map<String, String> sapUserMapping = getIamUserMapping();
            for(IamUser iamUser : iamUsers){
                //账号唯一标识（ad账号）
                String adAccount = iamUser.getPrincipalId();
                if(StringUtils.isEmpty(adAccount)){
                    continue;
                }

                IamUserAttribute iamUserAttr = iamUser.getAttributes();
                //根据IAM推送的SAP员工号获取FSSC自建的员工号
                String employeeId = iamUserAttr.getEmployeeNum();
                if(sapUserMapping.containsKey(employeeId)) {
                    employeeId = sapUserMapping.get(employeeId);
                }

                SysUser sysUser = new SysUser();
                sysUser.setUserName(adAccount);
                sysUser.setNickName(iamUserAttr.getRealName());
                sysUser.setUserHrId(employeeId);
                sysUser.setUserType(UserConstants.USER_TYPE_AD);
                //邮箱
                String email = iamUserAttr.getEmail();
                if(StringUtils.isNotEmpty(email)){
                    sysUser.setEmail(email);
                }

                //手机
                String phone = iamUserAttr.getPhone();
                if(StringUtils.isNotEmpty(phone)){
                    sysUser.setPhonenumber(phone);
                    //默认手机号, saveOrUpdateBatchIamUser-插入时保存, 更新时不做处理
                    sysUser.setWxUserId(phone);
                }

                //0为正常，1为禁用; UserConstants.NORMAL : UserConstants.USER_DISABLE
                String status = iamUser.getStatus();
                sysUser.setStatus(status);
                if(UserConstants.USER_DISABLE.equals(status)){
                    disableAds.add(adAccount);
                }

                //变更数据的创建时间
                Long createTime = iamUser.getCreateTime();
                if (createTime != null) {
                    sysUser.setWhenCreated(DateUtil.date(createTime));
                }

                //变更数据对应的变更事件时间戳
                Long eventTimestamp = iamUser.getEventTimestamp();
                if (eventTimestamp != null) {
                    sysUser.setWhenChanged(DateUtil.date(eventTimestamp));
                }

                sysUsers.add(sysUser);
            }

            if (!sysUsers.isEmpty()) {
                //禁用用户需删除角色、岗位信息
                if(CollUtil.isNotEmpty(disableAds)){
                    List<Long> disableUserIds = new ArrayList<>();
                    List<SysUser> existsUsers = sysUserService.selectUserByAd(disableAds);
                    for(SysUser user : existsUsers){
                        disableUserIds.add(user.getUserId());
                    }

                    Long[] userIdArray = disableUserIds.toArray(Long[]::new);
                    // 删除用户与角色关联
                    userRoleMapper.deleteUserRole(userIdArray);
                    // 删除用户与岗位关联
                    userPostMapper.deleteUserPost(userIdArray);
                }

                syncResult = sysUserService.saveOrUpdateBatchIamUser(sysUsers)  > 0;
            }

            //只通知IAM结果，不影响数据保存 zhoum 2025年6月10日 10:41
            notifyIamResult(iamSyncData, syncResult);
            return R.ok(iamSyncData);
        } catch (Exception e){
            log.error("接收IAM用户异常, {}", e.getMessage());
        }

        return R.fail();
    }

    /**
     * 异步返回IAM接收用户信息结果
     * @param iamSyncData 同步用户的数据
     * @return boolean true 成功；false 失败
     * @author zhouming
     * @date 2024年8月3日 15:35
     */
    public boolean notifyIamResult(IamSyncData iamSyncData, boolean syncResult) {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY +
                SystemParamEnum.IAM_USER_ORG.getParamCode());
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FSSC3);
        header.put(MuleHeaderContants.TARGET_SYS_ID, SystemIdConstants.IAM);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.IAM_USER_ORG.getServiceName());
        header.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        //调用接口
        Map<String, Object> originalParam = new HashMap<>();
        originalParam.put("code", syncResult ? IamConstants.SUCCESS : IamConstants.FAIL);
        originalParam.put("data", iamSyncData.getSign());
        originalParam.put("syncId", iamSyncData.getSyncId());
        //加密数据后推送IAM
        String md5Secret = MD5Util.getMd5String(appSecret);
        Map<String, Object> encryptParam = new HashMap<>();
        String encryptBody = SecurityUtil.encryptAES(JSONUtil.toJsonStr(originalParam), md5Secret);
        encryptParam.put("encryptBody", encryptBody);
        String requestJson = JSONUtil.toJsonStr(encryptParam);
        String respEntity = httpMuleService.doPost(muleUrl, requestJson, header, InterfaceType.IAM_USER.getName(), InterfaceType.IAM_USER);
        log.error(header.get(MuleHeaderContants.TRANS_ID) + ", " + respEntity);
        //返回
        Integer code = JSONUtil.parse(respEntity).getByPath("code", Integer.class);
        return IamConstants.SUCCESS.equals(code);
    }

    /**
     * 获取SAP员工号和EPM的关联
     * @return Map<String, String> 关联关系
     */
    private Map<String, String> getIamUserMapping(){
        List<SysUserIamMapping> userMappingList = userIamMappingService.list();
        if(CollUtil.isEmpty(userMappingList)){
            return Map.of();
        }

        // 使用 Stream API 将列表中的两个字段转换为 Map
        return userMappingList.stream().collect(Collectors.toMap(
                SysUserIamMapping::getUserIdSap,
                SysUserIamMapping::getUserIdFssc,
                (existingValue, newValue) -> {
                    // 自定义合并函数，例如选择使用第一个值
                    return existingValue;
                }
        ));
    }

}
