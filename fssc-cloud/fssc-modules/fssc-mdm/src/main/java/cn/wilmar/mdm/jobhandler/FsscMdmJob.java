package cn.wilmar.mdm.jobhandler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.domain.dto.CostCenterDetail;
import cn.wilmar.mdm.domain.dto.GeneralLedgerAccountDTO;
import cn.wilmar.mdm.service.IMdmSapAccountItemService;
import cn.wilmar.mdm.service.IMdmSapCostCenterService;
import cn.wilmar.mdm.service.IMdmSapWbsService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.system.api.domain.MdmSapWbs;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主数据相关的JOB
 * @date 2025/9/2 15:45
 */
@Component
@Slf4j
public class FsscMdmJob {
    private final IMdmSapCostCenterService costCenterService;
    private final IMdmSapAccountItemService accountItemService;
    private final IMdmSapWbsService wbsService;

    @Autowired
    public FsscMdmJob(IMdmSapCostCenterService costCenterService, IMdmSapAccountItemService accountItemService, IMdmSapWbsService wbsService) {
        this.costCenterService = costCenterService;
        this.accountItemService = accountItemService;
        this.wbsService = wbsService;
    }

    /**
     * 定时JOB从SAP查询成本中心主数据
     *
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/9/2 15:48
     */
    @XxlJob("getCostCenterFromSap")
    public void getCostCenterFromSap() {
        String param = XxlJobHelper.getJobParam();
        String dateFrom = DateUtil.format(DateUtil.yesterday(), DatePattern.PURE_DATE_FORMAT);
        String dateTo = DateUtil.format(new DateTime(), DatePattern.PURE_DATE_FORMAT);
        if (StringUtils.isNotEmpty(param)) {
            String[] params = param.split(",");
            if (params.length == 2) {
                dateFrom = params[0];
                dateTo = params[1];
            }
        }
        XxlJobHelper.log("开始同步成本中心主数据，开始时间：{}，截至时间：{}", dateFrom, dateTo);
        try {
            List<CostCenterDetail> costCenterDetails = costCenterService.getCostCenterFromSap(dateFrom, dateTo);
            if (CollUtil.isEmpty(costCenterDetails)) {
                XxlJobHelper.log("同步到的成本数据为空，开始时间：{}，截至时间：{}", dateFrom, dateTo);
                return;
            }
            List<MdmSapCostCenter> costCenterList = costCenterDetails.stream()
                    .map(costCenterDetail -> {
                        MdmSapCostCenter costCenter = new MdmSapCostCenter();
                        BeanUtils.copyProperties(costCenterDetail, costCenter);
                        costCenter.setDeleteFlag(CommonConstants.NORMAL);
                        if (StringUtils.equalsIgnoreCase(costCenterDetail.getActualPrimaryCostFreezeFlag(), SapConstant.DELETE_X)
                                || StringUtils.equalsIgnoreCase(costCenterDetail.getPlanPrimaryCostFreezeFlag(), SapConstant.DELETE_X)
                                || StringUtils.equalsIgnoreCase(costCenterDetail.getActualSecondaryCostsFreezeFlag(), SapConstant.DELETE_X)
                                || StringUtils.equalsIgnoreCase(costCenterDetail.getPlanSecondaryCostFreezeFlag(), SapConstant.DELETE_X)) {
                            costCenter.setDeleteFlag(CommonConstants.DELETED);
                        }
                        return costCenter;
                    }).toList();
            costCenterService.saveOrUpdate(costCenterList);
            XxlJobHelper.log("成本中心主数据同步完成，开始时间：{}，截至时间：{}，条目数：{}", dateFrom, dateTo, costCenterList.size());
        } catch (Exception e) {
            XxlJobHelper.log("同步成本中心主数据异常，开始时间：{}，截至时间：{}，异常信息:{}", dateFrom, dateTo, e.toString());
        }
    }

    @XxlJob("getGeneralLedgerAccountDTOFromSap")
    public void getGeneralLedgerAccountDTOFromSap() {
        String param = XxlJobHelper.getJobParam();

        String dateFrom = DateUtil.format(DateUtil.yesterday(), DatePattern.PURE_DATE_FORMAT);
        String dateTo = DateUtil.format(new DateTime(), DatePattern.PURE_DATE_FORMAT);
        if (StringUtils.isNotEmpty(param)) {
            String[] params = param.split(",");
            if (params.length == 2) {
                dateFrom = params[0];
                dateTo = params[1];
            }
        }
        XxlJobHelper.log("开始同步总账科目主数据，开始时间：{}，截至时间：{}", dateFrom, dateTo);
        try {
            List<GeneralLedgerAccountDTO.AccountItem> accountItemList = accountItemService.getAccountItemFromSap(dateFrom, dateTo);
            if (CollUtil.isEmpty(accountItemList)) {
                XxlJobHelper.log("同步到的总账科目数据为空，开始时间：{}，截至时间：{}", dateFrom, dateTo);
                return;
            }
            List<MdmSapAccountItem> mdmSapAccountItemList = accountItemList.stream()
                    .map(accountItem -> {
                        MdmSapAccountItem mdmSapAccountItem = new MdmSapAccountItem();
                        BeanUtils.copyProperties(accountItem, mdmSapAccountItem);
                        mdmSapAccountItem.setDeleteFlag(CommonConstants.NORMAL);
                        if (StringUtils.equalsIgnoreCase(accountItem.getIsFreeze(), SapConstant.DELETE_X)
                                || StringUtils.equalsIgnoreCase(accountItem.getIsDelete(), SapConstant.DELETE_X)
                                || StringUtils.equalsIgnoreCase(accountItem.getIsDelete2(), SapConstant.DELETE_X)) {
                            mdmSapAccountItem.setDeleteFlag(CommonConstants.DELETED);
                        }
                        return mdmSapAccountItem;
                    }).toList();
            accountItemService.saveOrUpdate(mdmSapAccountItemList);
            XxlJobHelper.log("总账科目主数据同步完成，开始时间：{}，截至时间：{}，条目数：{}", dateFrom, dateTo, mdmSapAccountItemList.size());
        } catch (Exception e) {
            XxlJobHelper.log("同步总账科目主数据异常，开始时间：{}，截至时间：{}，异常信息:{}", dateFrom, dateTo, e.toString());
        }
    }

    @XxlJob("getMdmSapWbs")
    public void getMdmSapWbs() {
        String param = XxlJobHelper.getJobParam();

        String dateFrom = DateUtil.format(DateUtil.yesterday(), DatePattern.PURE_DATE_FORMAT);
        String dateTo = DateUtil.format(new DateTime(), DatePattern.PURE_DATE_FORMAT);
        if (StringUtils.isNotEmpty(param)) {
            String[] params = param.split(",");
            if (params.length == 2) {
                dateFrom = params[0];
                dateTo = params[1];
            }
        }
        XxlJobHelper.log("开始同步WBS主数据，开始时间：{}，截至时间：{}", dateFrom, dateTo);
        try {
            List<MdmSapWbs> mdmSapWbsList = wbsService.getMdmSapWbsFromSap(dateFrom, dateTo);
            if (CollUtil.isEmpty(mdmSapWbsList)) {
                XxlJobHelper.log("同步到的WBS数据为空，开始时间：{}，截至时间：{}", dateFrom, dateTo);
                return;
            }
            wbsService.receiveSapWbsData(mdmSapWbsList);
            XxlJobHelper.log("WBS主数据同步完成，开始时间：{}，截至时间：{}，条目数：{}", dateFrom, dateTo, mdmSapWbsList.size());
        } catch (Exception e) {
            XxlJobHelper.log("同步WBS主数据异常，开始时间：{}，截至时间：{}，异常信息:{}", dateFrom, dateTo, e.toString());
        }
    }
}
