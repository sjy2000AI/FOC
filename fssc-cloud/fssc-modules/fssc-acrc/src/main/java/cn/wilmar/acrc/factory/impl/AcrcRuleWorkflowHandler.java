package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.dto.RuleResultMsg;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory.impl
 * @className: AcrcRuleWorkflowHandler
 * @description: 客户结算规则配置流程
 * @author: guofeng5
 * @createAt: 2024-04-29 19:24
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 19:24
 * @comments: 单据审批完成时，将数据推送至SAP
 * @version: V1.0
 */
@Slf4j
public class AcrcRuleWorkflowHandler implements AcrcWorkflowOperator {
    @Override
    public boolean workflowComplete(String businessId) {
        try {
            if(StringUtils.isEmpty(businessId)){
                return false;
            }

            //审批完成需要更新创建时间，报表使用 2025-1-3 13:26:44-ymr
            IAcrcFormRuleBasisService ruleBasisService = SpringUtils.getBean(IAcrcFormRuleBasisService.class);
            ruleBasisService.update(
                    new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                            .set(AcrcFormRuleBasis::getRptCreateTime, AcrcRuleUtil.getEarliestCompleteTime(businessId))
                            .eq(AcrcFormRuleBasis::getBusinessId, businessId)
            );

            IAcrcFormRuleService ruleService = SpringUtils.getBean(IAcrcFormRuleService.class);
            RuleResultMsg returnMsg = ruleService.approveFinish(businessId);
            return ObjectUtil.isNotEmpty(returnMsg) && returnMsg.getEmType().equals(StacConstant.COMM_RESULT_S);
        } catch (BeansException e) {
            log.error(e.getMessage());
            return false;
        }
    }
}