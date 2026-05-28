package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteDiffService;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.api.factory
 * @ClassName: RemoteDiffFallbackFactory
 * @Description: 对账差异处理远程服务降级处理
 * @Author: yangmingrui
 * @CreateAt: 2024-03-27 9:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-27 9:49
 * @Comments: 对账差异处理远程服务降级处理
 * @version: V1.0
 */
@Component
public class RemoteDiffFallbackFactory implements FallbackFactory<RemoteDiffService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteDiffFallbackFactory.class);

    @Override
    public RemoteDiffService create(Throwable throwable) {
        log.error("对账差异处理远程服务调用失败:{}", throwable.getMessage());
        return new RemoteDiffService() {
            @Override
            public R<Boolean> handleInventoryWsResponse(List<SapIdocStatusData> sapIdocStatusList, String source) {
                return R.fail("处理盘盈亏回写idoc数据服务失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmKmisPs>> searchSpreadPriceStrategy(SpreadPsFilterVo filter, String source) {
                return R.fail("查询价差可关联价策远程服务失败:" + throwable.getMessage());
            }
        };
    }
}
