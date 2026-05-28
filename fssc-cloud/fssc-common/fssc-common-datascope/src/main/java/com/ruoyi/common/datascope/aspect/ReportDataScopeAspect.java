package com.ruoyi.common.datascope.aspect;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datascope.annotation.ReportDataScope;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteSysCommonService;
import com.ruoyi.system.api.domain.SysRptAuth;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 报表数据权限过滤处理
 * @date 2024/9/30 10:35
 */
@Aspect
@Component
public class ReportDataScopeAspect {

    private final RemoteSysCommonService remoteSysCommonService;

    @Value("${schema.fssc.system}")
    private String systemSchema;

    public static final String DATA_SCOPE = "reportDataScope";

    @Autowired
    public ReportDataScopeAspect(RemoteSysCommonService remoteSysCommonService) {
        this.remoteSysCommonService = remoteSysCommonService;
    }

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, ReportDataScope controllerDataScope) {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    protected void handleDataScope(final JoinPoint joinPoint, ReportDataScope controllerDataScope) {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (StringUtils.isNotNull(loginUser)) {
            SysUser currentUser = loginUser.getSysUser();
            // 如果是超级管理员，则不过滤数据
            if (StringUtils.isNotNull(currentUser) && !currentUser.isAdmin()) {
                String permission = StringUtils.defaultIfEmpty(controllerDataScope.permission(), SecurityContextHolder.getPermission());
                dataScopeFilter(joinPoint, systemSchema, currentUser, controllerDataScope.reportId(), controllerDataScope.companyAlias(), permission);
            }
        }
    }

    private void dataScopeFilter(final JoinPoint joinPoint, String systemSchema, SysUser user, String reportId, String companyAlias, String permission) {

        R<List<SysRptAuth>> result = remoteSysCommonService.getByReportId(user.getUserName(), reportId, SecurityConstants.INNER);
        List<SysRptAuth> rptAuthList = result.getData();
        //new一个新的list
        List<String> newBukrsList = new ArrayList<>();
        //将当前用户的所属的公司代码加入，因为默认可以查询自己所属公司的数据
        newBukrsList.add("'" + StrUtil.trimToEmpty(user.getBukrs()) + "'");
        if (CollUtil.isNotEmpty(rptAuthList)) {
            //如果有通配的公司代码权限，则直接返回
            if (rptAuthList.stream().anyMatch(rptAuth -> rptAuth.getBukrs().equals(CommonConstants.COMM_MATCH))) {
                return;
            }
            List<String> bukrsList = rptAuthList.stream().map(s -> "'" + StrUtil.trimToEmpty(s.getBukrs()) + "'").toList();
            newBukrsList.addAll(bukrsList);
        }

        StringBuilder sqlString = new StringBuilder();
        sqlString.append(StringUtils.format(" or {}.bukrs in ({}) ", companyAlias, String.join(",", newBukrsList)));
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")");
        }
    }

    /**
     * 拼接权限sql前先清空params.dataScope参数防止注入
     */
    private void clearDataScope(final JoinPoint joinPoint) {
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }
}
