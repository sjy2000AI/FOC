package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.constant.NotifyAcctConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.IAcrcFormNotifyAcctService;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账流程审批完成处理逻辑
 * @date 2025/4/27 9:41
 */
@Slf4j
public class AcrcNotifyAcctHandler implements AcrcWorkflowOperator {

    /**
     * 审批完成后，本期是否结算选择“是”后，自动删除历史已记录的未结算账单时间及区间
     *
     * @param businessId 单据号
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/4/27 9:42
     */
    @Override
    public boolean workflowComplete(String businessId) {
        IAcrcFormNotifyAcctService acrcFormNotifyAcctService = SpringUtils.getBean(IAcrcFormNotifyAcctService.class);
        //1.根据businessId查询是否结算字段
        AcrcFormNotifyAcctVO acrcFormNotifyAcctVO = acrcFormNotifyAcctService.getFormData(businessId);
        AcrcFormNotifyAcct notifyAcct = acrcFormNotifyAcctVO.getNotifyAcct();
        if (ObjectUtil.equals(NotifyAcctConstant.YES_SETTLEMENT_FLAG, notifyAcct.getSettlementFlag())) {
            log.info("通知对账单据：{} 是否结算选择“是”后，自动删除历史已记录的未结算账单时间及区间！", businessId);
            //本期是否结算选择“是”后，自动删除历史已记录的未结算账单时间及区间
            return acrcFormNotifyAcctService.clearUnsettledPeriod(acrcFormNotifyAcctVO);
        } else if (ObjectUtil.equals(NotifyAcctConstant.DELAY_SETTLEMENT_FLAG, notifyAcct.getSettlementFlag())) {
            log.info("通知对账单据：{} 若“本期是否结算”选择“否-暂缓结算”则审批完成后记录未结算数据区间！", businessId);
            //本期是否结算选择“2-暂缓结算”后，提交时后台记录本次暂缓结算账单日及对应的结算数据区间
            String billDate = DateUtil.format(notifyAcct.getBillDate(), "yyyy-MM-dd");
            String settlementPeriod = notifyAcct.getSettlementPeriod();
            String unsettledDatePeriod = notifyAcct.getUnsettledDatePeriod();
            //unsettledDatePeriod为空表示是上次结算后的第一次暂缓结算
            if (StringUtils.isEmpty(unsettledDatePeriod) && StringUtils.isNotEmpty(billDate)) {
                notifyAcct.setUnsettledDatePeriod(StringUtils.format("{}:{}", billDate, StringUtils.trim(settlementPeriod)));
                return acrcFormNotifyAcctService.updateUnsettledPeriod(notifyAcct);
            }
        }
        return true;
    }
}
