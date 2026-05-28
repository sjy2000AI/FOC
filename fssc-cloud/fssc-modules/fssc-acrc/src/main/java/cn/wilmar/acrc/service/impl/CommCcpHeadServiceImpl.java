package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.CommCcpHeadMapper;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.StacUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.MdmCustomerMgtAttr;
import com.ruoyi.system.api.domain.MdmCustomerSales;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: CCP流程抬头表【comm_ccp_head】的数据库操作Service实现
 * @Author: xinpu
 * @Date: 2023-12-26 09:11
 * @version: v1.0
 **/
@Service
@Slf4j
public class CommCcpHeadServiceImpl extends ServiceImpl<CommCcpHeadMapper, CommCcpHead>
        implements ICommCcpHeadService {
    // 主数据服务
    private final RemoteMdmDataService remoteMdmDataService;
    private final RemoteMdmCustomerService remoteMdmCustomerService;
    private final RemoteUserService userService;
    private final RemoteMdmDataService mdmDataService;
    private final CommCcpHeadMapper commCcpHeadMapper;

    @Autowired
    public CommCcpHeadServiceImpl(RemoteMdmDataService remoteMdmDataService,
                                  RemoteMdmCustomerService remoteMdmCustomerService,
                                  RemoteUserService userService,
                                  RemoteMdmDataService mdmDataService,
                                  CommCcpHeadMapper commCcpHeadMapper) {
        this.remoteMdmDataService = remoteMdmDataService;
        this.remoteMdmCustomerService = remoteMdmCustomerService;
        this.userService = userService;
        this.mdmDataService = mdmDataService;
        this.commCcpHeadMapper = commCcpHeadMapper;
    }

    @Override
    public boolean completeAndSaveHead(CommCcpHead head) {
        // 待补充字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3 编码，销售区域信息
        completeHead(head);
        // 入库
        return save(head);
    }

    @Override
    public void completeHead(CommCcpHead head) {
        // 待补充字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3 编码，销售区域信息
        R<MdmSapBukrs> bukrsR = remoteMdmDataService.getByBukrs(head.getBukrs());
        if (bukrsR.getCode() == Constants.SUCCESS && bukrsR.getData() != null) {
            // 公司性质（1营销公司）
            head.setGstype(bukrsR.getData().getGstype());
        }
        if (StringUtils.isNotEmpty(head.getCustomer())) {
            R<List<MdmCustomerSales>> custSalesR = remoteMdmDataService.getCustSales(head.getBukrs(), head.getSalesOrg(), head.getBu(), head.getCustomer());
            if (custSalesR.getCode() == Constants.SUCCESS && CollUtil.isNotEmpty(custSalesR.getData())) {
                MdmCustomerSales customerSales = custSalesR.getData().getFirst();
                // 客户组3 编码，销售区域信息
                head.setKvgr3(customerSales.getKvgr3());
                head.setBzirk(customerSales.getBzirk());
            }
            R<MdmCustomerMgtAttr> remoteR = remoteMdmCustomerService.getCustMgtAttrByBu(head.getSalesOrg(), head.getBu(), head.getCustomer(), SecurityConstants.INNER);
            if (remoteR.getCode() == Constants.SUCCESS && ObjectUtil.isNotNull(remoteR.getData())) {
                // 赋值客户小类
                head.setZkhxldm(remoteR.getData().getZkhxldm());
            }
        }
    }

    @Override
    public void fillUpCommonFields(CommCcpHead head) {
        if (StringUtils.isNotEmpty(head.getApplicant())) {
            return;
        }
        //获取当前人
        SysUser sysUser = null;
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            sysUser = userByAd.getData();
        }
        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //按员工号获取员工主数据
            head.setApplicant(sysUser.getUserName());
            head.setApplicantTxt(sysUser.getUserFullName());
            head.setCreateByTxt(sysUser.getUserFullName());
            head.setCompany(sysUser.getBukrs());
            R<MdmSapBukrs> byBukrs = mdmDataService.getByBukrs(sysUser.getBukrs());
            if (ObjectUtil.isNotEmpty(byBukrs.getData())) {
                head.setCompanyTxt(byBukrs.getData().getName1());
            }
            head.setDepartment(sysUser.getDeptId());
            head.setDepartmentTxt(sysUser.getDeptName());
            head.setTelNum(sysUser.getPhonenumber());
            head.setApplicantLevel(sysUser.getEmpLevel());
        }
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(head);
    }

    @Override
    @Slave
    public CommCcpHead searchHeadByBusinessId(String businessId) {
        List<CommCcpHead> headList = list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId));
        if (CollUtil.isEmpty(headList)) {
            return null;
        } else {
            CommCcpHead head = headList.getFirst();
            if (StacConstant.PROC_TYPE.equals(head.getProcType())) {
                IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
                boolean hasDeduction = StacUtil.hasAccountDeduction(rvDetailService.queryStacRvDataById(businessId));
                head.setExistAccountDeduction(hasDeduction ? 1 : 0);
            }
            return head;
        }
    }

    @Override
    public CommCcpHead searchHeadByFlowInstanceId(String flowInstanceId) {
        List<CommCcpHead> headList = list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getFlowInstanceId, flowInstanceId));
        if (CollUtil.isEmpty(headList)) {
            return null;
        } else {
            return headList.getFirst();
        }
    }

    @Override
    public boolean delHeadByBusinessId(String businessId) {
        return remove(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId));
    }

    @Slave
    @Override
    public List<CommCcpHead> searchCommByBatchNo(String batchNo) {
        return list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBatchNo, batchNo));
    }

    @Override
    public List<CommCcpHead> queryinventoryHead(Date createAt) {
        return list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBusinessType, AcrcConstant.BUSINESS_TYPE_INVENTORY)
                .lt(null != createAt, CommCcpHead::getCreateTime, createAt)
        );
    }

    @Override
    public void removeByBusinessId(List<String> busIdList) {
        if (CollUtil.isEmpty(busIdList)) {
            return;
        }
        remove(new LambdaUpdateWrapper<CommCcpHead>()
                .in(CommCcpHead::getBusinessId, busIdList));
    }

    @Override
    public void updateCommCcpHeadRemarks(String businessId, String msgTxt) {
        update(new LambdaUpdateWrapper<CommCcpHead>()
                .set(CommCcpHead::getRemarks, msgTxt)
                .eq(CommCcpHead::getBusinessId, businessId));
    }

    @Override
    public List<CommCcpHead> getMergeAcctData(CommCcpHead head) {
        if(ObjectUtil.isEmpty(head) || StringUtils.isEmpty(head.getSalesOrg())
            || StringUtils.isEmpty(head.getCustomer()) || StringUtils.isEmpty(head.getBu())){
            return Collections.emptyList();
        }

        List<CommCcpHead> list = commCcpHeadMapper.getMergeAcctData(head);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }

        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<String> businessIds = list.stream()
                .map(CommCcpHead::getBusinessId)
                .distinct()
                .toList();

        List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(businessIds);
        if (CollUtil.isEmpty(procList)) {
            return Collections.emptyList();
        }

        String completedState = ProcessConstants.Status.COMPLETED.getState();
        String canceledState = ProcessConstants.Status.CANCELED.getState();

        Map<String, String> procMap = procList.stream()
                .collect(Collectors.toMap(
                        FlowInstance::getBusinessId,
                        FlowInstance::getStatus,
                        (oldValue, newValue) -> newValue
                ));
        String curBusId = head.getBusinessId();
        List<CommCcpHead> rs = list.stream()
                .filter(item -> {
                    String businessId = item.getBusinessId();
                    String status = procMap.getOrDefault(businessId, null);
                    return (StringUtils.isEmpty(status)
                            || (!completedState.equals(status) && !canceledState.equals(status)))
                            && !curBusId.equals(businessId);
                })
                .toList();
        if(CollUtil.isNotEmpty(rs)){
            Integer formId = BatchFormUtils.getFormId(
                    AcrcProcTypeEnum.AR03.getProcType(), AcrcConstant.BUSINESS_TYPE_MATCH);
            rs.forEach(item-> item.setFormId(formId));
        }
        return rs;
    }
}




