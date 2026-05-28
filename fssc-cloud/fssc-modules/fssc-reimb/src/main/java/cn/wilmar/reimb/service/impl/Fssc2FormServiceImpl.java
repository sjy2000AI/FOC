package cn.wilmar.reimb.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import cn.wilmar.reimb.service.IFssc2FormService;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 构建FSSC2.0的待办详情界面url
 * @date 2024/9/9 17:45
 */
@Service
public class Fssc2FormServiceImpl implements IFssc2FormService {

    @Value("${fssc2.mobile.formUrlPrefix}")
    private String formUrlPrefix;

    @Value("${fssc2.mobile.scanQrCodeUrl}")
    private String scanQrCodeUrl;

    private final RemoteUserService userService;

    @Autowired
    public Fssc2FormServiceImpl(RemoteUserService userService) {
        this.userService = userService;
    }

    @Override
    public String getMaycurFormUrl(String formCode, String businessId, String processId, String taskId, String taskType, String flag) {
        //当前登录用户的HR员工号
        R<SysUser> userResult = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        SysUser user;
        if (userResult.getCode() == Constants.SUCCESS) {
            user = userResult.getData();
        } else {
            throw new ServiceException(StringUtils.format("生成FSSC2.0待办申请详情页面时，获取用户信息失败！{}", userResult.getMsg()));
        }
        //HR员工工号
        String hrUserId = user.getUserHrId();
        //普通审批节点才允许加签
        String isSign = ObjectUtil.equals("T0", taskType) ? "Y" : "N";
        Map<String, Object> paramMap = HashMap.newHashMap(9);
        //单据类型
        paramMap.put("FormType", formCode);
        //任务ID
        if (StringUtils.isNotEmpty(taskId)) {
            paramMap.put("TaskId", taskId);
        }
        //流程编号
        paramMap.put("ProcessInstanceId", processId);
        //HR员工号
        paramMap.put("touser", hrUserId);
        //单据号
        paramMap.put("FormID", businessId);
        //待办类型
        paramMap.put("TaskType", taskType);
        //是否加签
        paramMap.put("IsSign", isSign);
        paramMap.put("systemId", "CE");
        //0表示打开待办详情  1表示从从已办打开详情
        paramMap.put("flag", flag);
        //增加打开来源
        paramMap.put("openFrom", SystemIdConstants.FSSC3);
        return HttpUtil.urlWithForm(formUrlPrefix, paramMap, StandardCharsets.UTF_8, false);
    }

    /**
     * 调用FSSC2.0的投档扫描记录
     * @param qrCode 条形码
     * @return: java.lang.String 成功、失败
     * @author: zhouming
     * @time: 2024年11月21日 14:29
     */
    @Override
    public R<Boolean> saveQrCode(String qrCode) {
        Map<String, Object> paramMap = HashMap.newHashMap(1);
        paramMap.put("barCode", qrCode);
        String result = HttpUtil.get(scanQrCodeUrl, paramMap);
        return R.ok("true".equals(result));
    }
}
