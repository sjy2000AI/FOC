package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.rfc.StacRvEmStatus;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperator;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.IStacFormReceiveRvService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: StacInvalidHandler
 * @Description: 清账流程作废处理类
 * @Author: yangmingrui
 * @CreateAt: 2025-05-13 8:48
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-13 8:48
 * @Comments: 清账流程作废处理类
 * @version: V1.0
 */
@Slf4j
public class StacInvalidHandler implements AcrcWorkflowInvalidOperator {
    @Override
    public boolean workflowInvalid(CommCcpHead head) {
        log.info("清账流程作废处理业务逻辑，入参：{}", head);
        if(ObjectUtil.isNotEmpty(head) && (AcrcProcTypeEnum.AR0901.getProcType().equals(head.getBusinessType())
        || AcrcProcTypeEnum.AR0902.getProcType().equals(head.getBusinessType()))){
            String businessId = head.getBusinessId();
            IAcrcFormStacService stacService = SpringUtil.getBean(IAcrcFormStacService.class);
            // 清账流程作废需要将状态回传SAP，以便sap修改标记允许rv单重新推送
            StacRvEmStatus rs = stacService.rvStatusCallback(businessId);
            log.info("清账流程作废处理业务逻辑，结果：{}", rs);

            IStacFormRvDetailService rvDetailService = SpringUtils.getBean(IStacFormRvDetailService.class);
            //查询rv单信息，将接收信息备份至历史表
            List<StacFormRvDetail> list = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                    .eq(StacFormRvDetail::getBusinessId, businessId));
            if(CollUtil.isNotEmpty(list)){
                String bankrefid = list.getFirst().getBankrefid();
                log.info("作废完成将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{}", bankrefid, businessId);
                IStacFormReceiveRvService receiveRvService = SpringUtils.getBean(IStacFormReceiveRvService.class);
                receiveRvService.receiveRvBack(bankrefid, businessId);
            }

            return ObjectUtil.isNotEmpty(rs) && StacConstant.COMM_RESULT_S.equals(rs.getEmResult());
        }
        return true;
    }
}
