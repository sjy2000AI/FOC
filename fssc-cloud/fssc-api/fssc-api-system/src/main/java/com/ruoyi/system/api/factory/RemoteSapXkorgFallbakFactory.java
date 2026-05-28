package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmSapXkorgService;
import com.ruoyi.system.api.domain.MdmSapXkorg;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteSapXkorgFallbakFactory
 * @Description: SAP虚拟销售组织服务FallbakFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-03-01 15:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-01 15:51
 * @Comments: SAP虚拟销售组织服务FallbakFactory
 * @version: V1.0
 */
@Component
public class RemoteSapXkorgFallbakFactory implements FallbackFactory<RemoteMdmSapXkorgService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteSapXkorgFallbakFactory.class);

    @Override
    public RemoteMdmSapXkorgService create(Throwable throwable) {
        log.error("SAP产品组服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmSapXkorgService(){
            @Override
            public R<List<MdmSapXkorg>> getSapXkorg(String vkorg, String kunnr, String kunwe, String source) {
                return R.fail("SAP虚拟销售组织获取失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapXkorg>> getAll(String source) {
                return R.fail("SAP虚拟销售组织获取失败:" + throwable.getMessage());
            }
        };
    }
}
