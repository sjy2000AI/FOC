package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * SAP公司主数据服务
 *
 * @author guof
 * @createAt: 2024-01-30 20:22
 */
@Component
public class RemoteMdmSapBukrsFallbackFactory implements FallbackFactory<RemoteMdmSapBukrsService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteMdmSapBukrsFallbackFactory.class);

    @Override
    public RemoteMdmSapBukrsService create(Throwable throwable) {
        log.error("SAP公司主数据服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmSapBukrsService() {
            @Override
            public R<List<MdmSapBukrs>> getAllCompanies() {
                return R.fail("获取所有公司代码主数据失败，" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapBukrs>> getFilteredCompanies(String filter, String source) {
                return R.fail("模糊查询公司代码主数据失败，" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapBukrs>> getSapCompanies() {
                return R.fail("获取SAP上线的公司代码主数据失败，" + throwable.getMessage());
            }

            @Override
            public R<MdmSapBukrs> getByBukrs(String bukrs) {
                return R.fail("根据公司代码查询主数据失败，" + throwable.getMessage());
            }
        };
    }
}
