package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.rfc.StacRvEmStatus;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.IStacFormReceiveRvService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory.impl
 * @className: StacWorkflowHandler
 * @description: 清账流程
 * @author: guofeng5
 * @createAt: 2024-04-29 19:17
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 19:17
 * @comments: 单据审批完成后，将关闭的RV单推送至SAP
 * @version: V1.0
 */
@Slf4j
public class StacWorkflowHandler implements AcrcWorkflowOperator {
    @Override
    public boolean workflowComplete(String businessId) throws SecurityException {
        log.info("清账流程审批完成，开始推送RV单信息至SAP");
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }
        try {
            IAcrcFormStacService stacService = SpringUtils.getBean(IAcrcFormStacService.class);
            StacRvEmStatus rvEmStatus = stacService.rvStatusCallback(businessId);
            IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
            //查询rv单信息，将接收信息备份至历史表
            List<StacFormRvDetail> list = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                    .eq(StacFormRvDetail::getBusinessId, businessId));
            if (CollUtil.isNotEmpty(list)) {
                String bankrefid = list.getFirst().getBankrefid();
                log.info("审批完成将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{}", bankrefid, businessId);
                IStacFormReceiveRvService receiveRvService = SpringUtils.getBean(IStacFormReceiveRvService.class);
                receiveRvService.receiveRvBack(bankrefid, businessId);
            }

            if (StacConstant.COMM_RESULT_S.equals(rvEmStatus.getEmResult())) {
                return true;
            }
            //RV状态回传失败，抛出异常
            throw new ServiceException("关闭RV单失败，原因：" + rvEmStatus.getEmResultMsg());
        } catch (Exception e) {
            log.error("关闭RV单失败，原因：" + e);
            throw new ServiceException("关闭RV单出现异常：" + e);
        }
    }
}
