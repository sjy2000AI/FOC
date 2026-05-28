package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteSapDivisionService;
import com.ruoyi.system.api.domain.MdmSapDivision;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteSapDivisionFallbakFactory
 * @Description: SAP产品组服务FallbakFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 18:04
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 18:04
 * @Comments: SAP产品组服务FallbakFactory
 * @version: V1.0
 */
@Component
public class RemoteSapDivisionFallbakFactory implements FallbackFactory<RemoteSapDivisionService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteSapDivisionFallbakFactory.class);
    @Override
    public RemoteSapDivisionService create(Throwable throwable) {
        log.error("SAP产品组服务调用失败:{}", throwable.getMessage());
        return new RemoteSapDivisionService() {
            @Override
            public R<List<MdmSapDivision>> getSapDivision(String spart, String vtext, String source) {
                return R.fail("SAP产品组获取失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDivision>> getAll(String source) {
                return R.fail("SAP产品组获取失败:" + throwable.getMessage());
            }
        };
    }
}
