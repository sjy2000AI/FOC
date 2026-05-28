package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteAcrcHeadService;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @className: RemoteAcrcHeadFallbackFactory.java
 * @description: 对账和差异处理表头外部服务降级处理
 * @author: xinpu
 * @date: 2023-12-27 10:04
 * @version: v1.0
 **/
@Component
public class RemoteAcrcHeadFallbackFactory implements FallbackFactory<RemoteAcrcHeadService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteAcrcHeadFallbackFactory.class);

    @Override
    public RemoteAcrcHeadService create(Throwable throwable) {
        log.error("对账和差异处理表头服务调用失败:{}", throwable.getMessage());

        return new RemoteAcrcHeadService() {
            @Override
            public R<Boolean> createHead(CommCcpHead head, String source) {
                return R.fail("保存表头数据失败:"+ throwable.getMessage());
            }

            @Override
            public R<Boolean> deleteHead(String businessId, String source) {
                return R.fail("保存表头数据失败:"+ throwable.getMessage());
            }

            @Override
            public R<Boolean> updateHead(CommCcpHead head, String source) {
                return R.fail("更新表头数据失败:"+ throwable.getMessage());
            }

            @Override
            public R<CommCcpHead> searchHeadByBusinessId(String businessId, String source) {
                return R.fail("查询表头数据失败:"+ throwable.getMessage());
            }

            @Override
            public R<InvoiceRequireDTO> getRequireAndBizOrderList(String businessId, String source) {
                return R.fail("查询开票要求和业务订单号列表失败:"+ throwable.getMessage());
            }
        };
    }
}
