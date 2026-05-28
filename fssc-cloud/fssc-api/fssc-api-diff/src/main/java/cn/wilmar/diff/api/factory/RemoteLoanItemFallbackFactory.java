package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteLoanItemService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description: 无法匹配流程外部服务降级处理
 * @Author: xinpu
 * @Date: 2024-01-22 9:48
 * @Version: v1.0
 **/
@Component
public class RemoteLoanItemFallbackFactory implements FallbackFactory<RemoteLoanItemService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteLoanItemFallbackFactory.class);

    @Override
    public RemoteLoanItemService create(Throwable throwable) {
        log.error("借贷项远程服务调用失败:{}", throwable.getMessage());
        return new RemoteLoanItemService() {
            @Override
            public R<Boolean> writeBackLoanData(List data) {
                return R.fail("回写借贷项和系统发票创建结果失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> writeBackInvoiceData(List data) {
                return R.fail("回写系统发票创建结果失败:" + throwable.getMessage());
            }
        };
    }
}
