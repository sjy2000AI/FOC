package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmVkorgService;
import com.ruoyi.system.api.domain.MdmSalesOrgnization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 销售组织主数据服务
 * @author guof
 * @createAt: 2024-01-30 20:22
 */
@Component
public class RemoteMdmVkorgFallbackFactory implements FallbackFactory<RemoteMdmVkorgService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteMdmVkorgFallbackFactory.class);

    @Override
    public RemoteMdmVkorgService create(Throwable throwable) {
        log.error("销售组织主数据服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmVkorgService() {
            @Override
            public R<List<MdmSalesOrgnization>> listAll() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSalesOrgnization>> listByBukrs(String bukrs) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }
        };
    }
}