package cn.wilmar.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.system.constant.IamConstants;
import cn.wilmar.system.domain.IamSyncData;
import cn.wilmar.system.domain.IamUser;
import cn.wilmar.system.domain.IamUserAttribute;
import cn.wilmar.system.mapper.SysUserPostMapper;
import cn.wilmar.system.mapper.SysUserRoleMapper;
import cn.wilmar.system.service.IIamUserService;
import cn.wilmar.system.service.ISysUserService;
import cn.wilmar.system.util.iam.MD5Util;
import cn.wilmar.system.util.iam.SecurityUtil;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class IamUserServicelmpl implements IIamUserService {

    @Value("${iam.appSecret}")
    private String appSecret;

    @Value("${iam.url}")
    private String iamUrl;

    private final ISysUserService sysUserService;
    private final HttpMuleService httpMuleService;

    private final SysUserRoleMapper sysUserRoleMapper;

    private final SysUserPostMapper sysUserPostMapper;

    @Autowired
    public IamUserServicelmpl(ISysUserService sysUserService, HttpMuleService httpMuleService, SysUserRoleMapper sysUserRoleMapper, SysUserPostMapper sysUserPostMapper) {
        this.sysUserService = sysUserService;
        this.httpMuleService = httpMuleService;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysUserPostMapper = sysUserPostMapper;
    }


    @Override
    public R<IamSyncData> receiveIamUserData(String encryptBody) {
        boolean syncResult = true;
        try {
            String md5Secret = MD5Util.getMd5String(appSecret);
            //解密
            String decryptBody = SecurityUtil.decryptAES(encryptBody, md5Secret);
            log.info("接收IAM推送的账号信息解密数据, {}", decryptBody);
            IamSyncData iamSyncData =JSONUtil.toBean(decryptBody,IamSyncData.class);
            List<IamUser> iamUsers =JSONUtil.toList(iamSyncData.getSyncData(),IamUser.class);
            if(CollUtil.isEmpty(iamUsers)){
                return R.ok();
            }
            List<FopSysUser> fopSysUsers=new ArrayList<>();
            //禁用用户需删除角色、岗位信息
//            List<String> disableAds = new ArrayList<>();
            for(IamUser iamUser :iamUsers){
                //账号唯一标识（ad账号）
                String adAccount = iamUser.getPrincipalId();
                if(StringUtils.isEmpty(adAccount)){
                    continue;
                }
                IamUserAttribute iamUserAttribute =iamUser.getAttributes();
                String employeeId = iamUserAttribute.getEmployeeNum();
                FopSysUser sysUser =new FopSysUser();
                sysUser.setUserName(adAccount);
                sysUser.setNickName(iamUserAttribute.getRealName());
                sysUser.setUserCode(employeeId);
                //邮箱
                String email = iamUserAttribute.getEmail();
                if(StringUtils.isNotEmpty(email)){
                    sysUser.setEmail(email);
                }
                //手机
                String phone = iamUserAttribute.getPhone();
                if(StringUtils.isNotEmpty(phone)){
                    sysUser.setPhonenumber(phone);
                }
                //0为正常，1为禁用;
                String status = iamUser.getStatus();
                sysUser.setStatus(status);
//                if(UserConstants.USER_DISABLE.equals(status)){
//                    disableAds.add(adAccount);
//                }

                Long createTime = iamUser.getCreateTime();
                if (createTime != null) {
                    sysUser.setWhenCreated(DateUtil.date(createTime));
                }

                //变更数据对应的变更事件时间戳
                Long eventTimestamp = iamUser.getEventTimestamp();
                if (eventTimestamp != null) {
                    sysUser.setWhenChanged(DateUtil.date(eventTimestamp));
                }

                fopSysUsers.add(sysUser);
            }
            if (!fopSysUsers.isEmpty()) {
//                if(CollUtil.isNotEmpty(disableAds)){
//                    List<Long> disableUserIds = new ArrayList<>();
//                    List<FopSysUser> existsUsers =sysUserService.selectUserByAd(disableAds);
//                    for(FopSysUser user : existsUsers){
//                        disableUserIds.add(user.getUserId());
//                    }
//                    Long[] userIdArray = disableUserIds.toArray(Long[]::new);
//                    // 删除用户与角色关联
//                    sysUserRoleMapper.deleteUserRole(userIdArray);
//                    // 删除用户与岗位关联
//                    sysUserPostMapper.deleteUserPost(userIdArray);
//                }
                syncResult = sysUserService.saveOrUpdateBatchIamUser(fopSysUsers)  > 0;
                log.info("操作完成更新结束",syncResult);
            }
            if(!notifyIamResult(iamSyncData, syncResult)){
                throw new ServiceException("通知IAM用户同步结果失败");
            }

        } catch (Exception e) {
            log.error("接收IAM用户异常, ", e);
        }
        return R.ok();
    }

    /**
     * 异步返回IAM接收用户信息结果
     * @param iamSyncData 同步用户的数据
     * @return boolean true 成功；false 失败
     * @author shijunyi
     */
    public boolean notifyIamResult(IamSyncData iamSyncData, boolean syncResult) {
        //设置头部信息
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FOC);
        header.put(MuleHeaderContants.TARGET_SYS_ID, SystemIdConstants.IAM);
        header.put(MuleHeaderContants.SERVICE_NAME, "FOC");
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
        String respEntity = httpMuleService.doPost(iamUrl, requestJson, header, InterfaceType.FOC_IAM_USER.getName(), InterfaceType.FOC_IAM_USER);
        log.error(header.get(MuleHeaderContants.TRANS_ID) + ", " + respEntity);
        //返回
        Integer code = JSONUtil.parse(respEntity).getByPath("code", Integer.class);
        return IamConstants.SUCCESS.equals(code);
    }
}
