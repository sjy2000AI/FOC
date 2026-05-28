package com.ruoyi.system.jobhandler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.domain.LdapUser;
import com.ruoyi.system.domain.vo.ItCompany;
import com.ruoyi.system.domain.vo.mdm.*;
import com.ruoyi.system.service.*;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.jobhandler
 * @className: FsscSystemJob
 * @description: 系统模块后台任务
 * @author: guofeng5
 * @createAt: 2024-03-12 19:57
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-12 19:57
 * @comments: 系统模块后台任务
 * @version: V1.0
 */
@Component
@Slf4j
public class FsscSystemJob {

    private final IMdmSapBukrsService bukrsService;

    private final IMdmSapYwxService ywxService;

    private final IMdmVendorBukrsService vendorBukrsService;

    private final IMdmSapSalesLineService salesLineService;
    private final IMdmHrDataService mdmHrDataService;
    private final ISysHrUserService sysHrUserService;
    private final ISysDeptService sysDeptService;
    private final IMdmControlAreasService controlAreasService;
    private final ILdapUserService ldapUserService;
    private final ISysUserService sysUserService;

    @Autowired
    public FsscSystemJob(IMdmSapBukrsService bukrsService,
                         IMdmSapYwxService ywxService,
                         IMdmVendorBukrsService vendorBukrsService,
                         IMdmSapSalesLineService salesLineService,
                         IMdmHrDataService mdmHrDataService,
                         ISysHrUserService sysHrUserService,
                         ISysDeptService sysDeptService,
                         IMdmControlAreasService controlAreasService,
                         ILdapUserService ldapUserService,
                         ISysUserService sysUserService) {
        this.bukrsService = bukrsService;
        this.ywxService = ywxService;
        this.vendorBukrsService = vendorBukrsService;
        this.salesLineService = salesLineService;
        this.mdmHrDataService = mdmHrDataService;
        this.sysHrUserService = sysHrUserService;
        this.sysDeptService = sysDeptService;
        this.controlAreasService = controlAreasService;
        this.ldapUserService = ldapUserService;
        this.sysUserService = sysUserService;
    }

    /**
     * 定时同步公司代码主数据
     */
    @XxlJob("synMdmSapBukrs")
    public void synMdmSapBukrs() {
        MuleResultSapBukrsVO result = bukrsService.synMdmSapBukrs();
        if (ObjectUtil.isNotEmpty(result)) {
            List<ItCompany> list = result.getItCompany();
            if (CollUtil.isNotEmpty(list)) {
                List<MdmSapBukrs> bukrsList = new ArrayList<>();
                list.forEach(item -> {
                    MdmSapBukrs bukrs = new MdmSapBukrs();
                    BeanUtil.copyProperties(item, bukrs);
                    bukrs.setGstype(SapConstant.GS_TYPE_FACTORY);
                    if (SapConstant.GS_TYPE_1.equals(item.getGstype())) {
                        bukrs.setGstype(SapConstant.GS_TYPE_MARKETING);
                    }
                    bukrs.setZnonsap(SapConstant.SAP_NOT_ONLINE);
                    if (SapConstant.SAP_ONLINE_FLAG.equals(item.getZnonsap())) {
                        bukrs.setZnonsap(SapConstant.SAP_ONLINE);
                    }
                    bukrsList.add(bukrs);
                });
                bukrsService.saveOrUpdate(bukrsList);
            }

        }
    }

    /**
     * 同步记账用业务线
     */
    @XxlJob("synSapYwx")
    public void synSapYwx() {
        MuleResultYwxVO result = ywxService.synSapYwx();
        if (ObjectUtil.isNotEmpty(result)) {
            List<MdmSapYwx> ywxList = result.getItPay();
            if (CollUtil.isNotEmpty(ywxList)) {
                ywxService.insertBatch(ywxList);
            }
        }
    }

    /**
     * 同步关联方客户主数据
     */
    @XxlJob("synSapVendorBukrs")
    public void synSapVendorBukrs() {
        MuleResultVendorBukrsVO result = vendorBukrsService.synSapVendorBukrs();
        if (ObjectUtil.isNotEmpty(result)) {
            List<MdmVendorBukrs> itGlfdz = result.getItGlfdz();
            if (CollUtil.isNotEmpty(itGlfdz)) {
                vendorBukrsService.insertBatch(itGlfdz);
            }
        }
    }

    /**
     * 同步关销售业务线信贷范围产品组主数据
     */
    @XxlJob("synSapSalesLine")
    public void synSapSalesLine() {
        MuleResultSalesYlineVO result = salesLineService.synSapSalesLine();
        if (ObjectUtil.isNotEmpty(result)) {
            List<MdmSapSalesLine> itYlcrdi = result.getItYlcrdi();
            if (CollUtil.isNotEmpty(itYlcrdi)) {
                salesLineService.insertBatch(itYlcrdi);
            }
        }
    }

    @XxlJob("updateHrUser")
    public void updateHrUser() {
        Date dateTime = null;
        String jobParams = XxlJobHelper.getJobParam();
        if (StringUtils.isNotEmpty(jobParams)) {
            dateTime = DateUtil.parse(jobParams);
        } else {
            //查询前2个小时的数据
            dateTime = DateUtil.offsetHour(DateUtil.date(), -2);
        }
        List<SysHrUser> updatedHrUserData = mdmHrDataService.getUpdatedHrUserData(dateTime);
        if (CollUtil.isNotEmpty(updatedHrUserData)) {
            sysHrUserService.saveOrUpdateBactch(updatedHrUserData);
        }

    }

    @XxlJob("updateHrOrg")
    public void updateHrOrg() {
        Date dateTime = null;
        String jobParams = XxlJobHelper.getJobParam();
        if (StringUtils.isNotEmpty(jobParams)) {
            dateTime = DateUtil.parse(jobParams);
        } else {
            //查询前2个小时的数据
            dateTime = DateUtil.offsetHour(DateUtil.date(), -2);
        }
        List<SysDept> updatedOrgData = mdmHrDataService.getUpdatedHrOrgData(dateTime);
        if (CollUtil.isNotEmpty(updatedOrgData)) {
            sysDeptService.saveOrUpdateBactch(updatedOrgData);
        }
    }


    @XxlJob("synControlAreas")
    public void synControlAreas() {
        //查询SAP信贷控制范围主数据
        MuleResultControlAreasVO result = controlAreasService.synControlAreas();
        if (ObjectUtil.isNotEmpty(result)) {
            List<MdmControlAreas> itCredit = result.getItCredit();
            if (CollUtil.isNotEmpty(itCredit)) {
                controlAreasService.insertBatch(itCredit);
            }
        }
    }

    /**
     * 同步LDAP用户信息
     *
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/5/27 10:02
     */
    @XxlJob("syncLdapUser")
    public void syncLdapUser() {
        String startDate = "", endDate = "";
        String jobParams = XxlJobHelper.getJobParam();
        if (StringUtils.isNotEmpty(jobParams)) {
            String[] params = jobParams.split(",");
            startDate = params[0];
            endDate = params[1];
        } else {
            startDate = endDate = DateUtil.format(DateUtil.yesterday(), DatePattern.PURE_DATE_FORMAT);
        }
        List<LdapUser> ldapUsers = ldapUserService.getLdapUser(startDate, endDate);
        List<SysUser> sysUsers = new ArrayList<>();
        ldapUsers.forEach(ldapUser -> {
            SysUser sysUser = new SysUser();
            sysUser.setUserName(ldapUser.getSAMAccountName());
            sysUser.setNickName(ldapUser.getDisplayName());
            sysUser.setUserHrId(ldapUser.getEmployeeID());
            sysUser.setUserType(UserConstants.USER_TYPE_AD);
            sysUser.setStatus(ldapUser.isEnabled() ? UserConstants.NORMAL : UserConstants.USER_DISABLE);
            if (StringUtils.isNotEmpty(ldapUser.getWhenCreated())) {
                sysUser.setWhenCreated(DateUtil.parse(ldapUser.getWhenCreated(), "yyyy-MM-dd"));
            }
            if (StringUtils.isNotEmpty(ldapUser.getWhenChanged())) {
                sysUser.setWhenChanged(DateUtil.parse(ldapUser.getWhenChanged(), "yyyy-MM-dd"));
            }
            sysUsers.add(sysUser);
        });
        if (!sysUsers.isEmpty()) {
            sysUserService.saveOrUpdateLdapBatch(sysUsers);
        }
    }
}
