package cn.wilmar.acrc.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.factory.VoucherOperator;
import cn.wilmar.acrc.factory.VoucherOperatorFactory;
import cn.wilmar.acrc.service.IAcrcVoucherService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcVoucherServiceImpl
 * @Description: 记账凭证服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-11-03 13:54
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-03 13:54
 * @Comments: 记账凭证服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcVoucherServiceImpl implements IAcrcVoucherService {

    private final ICommCcpHeadService commCcpHeadService;

    @Autowired
    public AcrcVoucherServiceImpl(ICommCcpHeadService commCcpHeadService) {
        this.commCcpHeadService = commCcpHeadService;
    }

    @Override
    public boolean receiveVoucher(PushBussSysDataDto data) {
        //记账凭证回写接口
        if(ObjectUtil.isEmpty(data) || ObjectUtil.isEmpty(data.getBody())){
            log.info("接收到对账平台记账凭证数据为空！");
            return false;
        }

        String businessId = data.getBody().getBusinessId();
        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if(ObjectUtil.isEmpty(commHead)){
            log.info("根据业务单号{}查询公共表头信息为空！", businessId);
            return false;
        }

        String procType = commHead.getProcType();
        VoucherOperator operator = VoucherOperatorFactory.getOperation(procType)
                .orElseThrow(() -> new IllegalArgumentException("Invalid service name"));
        return operator.receiveVoucherResult(data);
    }
}
