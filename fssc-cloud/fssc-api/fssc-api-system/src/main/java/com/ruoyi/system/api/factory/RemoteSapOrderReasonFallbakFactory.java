package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteSapOrderReasonService;
import com.ruoyi.system.api.domain.MdmSapOrderReason;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteSapOrderReasonFallbakFactory
 * @Description: sap订单原因服务FallbakFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-02-22 15:29
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-22 15:29
 * @Comments: sap订单原因服务FallbakFactory
 * @version: V1.0
 */
@Component
public class RemoteSapOrderReasonFallbakFactory implements FallbackFactory<RemoteSapOrderReasonService>{

    private static final Logger log = LoggerFactory.getLogger(RemoteSapOrderReasonFallbakFactory.class);

    @Override
    public RemoteSapOrderReasonService create(Throwable throwable) {
        log.error("SAP订单原因服务调用失败:{}", throwable.getMessage());
        return new RemoteSapOrderReasonService() {
            @Override
            public R<List<MdmSapOrderReason>> getSapOrderReason(String augru, String yx, String yxjd, String source) {
                return R.fail("SAP订单原因获取失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapOrderReason>> listAll(String source) {
                return R.fail("SAP订单原因获取失败:" + throwable.getMessage());
            }
        };
    }
}
