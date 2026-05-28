package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteAcrcReportService;
import cn.wilmar.acrc.api.domain.MasterData;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.api.factory
 * @className: RemoteAcrcReportFallbackFactory
 * @description: 对账模块报表跨服务调用降级处理
 * @author: lujunda
 * @createAt: 2026-03-19
 * @lastModifiedBy: lujunda
 * @lastModifiedAt: 2026-03-19
 * @comments: 对账模块报表跨服务调用降级处理1
 * @version: V1.0
 */
@Component
public class RemoteAcrcReportFallbackFactory implements FallbackFactory<RemoteAcrcReportService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteAcrcReportFallbackFactory.class);

    @Override
    public RemoteAcrcReportService create(Throwable throwable) {
        log.error("对账模块报表跨服务调用失败:{}", throwable.getMessage());
        return new RemoteAcrcReportService() {
            @Override
            public R<List<MasterData>> queryCustomerByGrpOrSystem(String grp, String system, String filter, String source) {
                return R.fail("按集团或系统查询客户信息跨服务调用失败");
            }

            @Override
            public R<List<MasterData>> getSystemInfo(String source) {
                return R.fail("查询对账开票规则中的所有系统跨服务调用失败");
            }

            @Override
            public R<List<String>> getGroupInfo(String source) {
                return R.fail("查询对账开票规则中的所有集团跨服务调用失败");
            }

        };
    }
}
