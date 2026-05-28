package cn.wilmar.flowable.api.factory;

import cn.wilmar.flowable.api.RemoteFlowFormDataService;
import cn.wilmar.flowable.api.domain.FlowFormData;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程公共表单数据的外部调用fallback factory
 * @date 2024/4/14 10:06
 */
@Slf4j
@Component
public class RemoteFlowFormDataFallbackFactory implements FallbackFactory<RemoteFlowFormDataService> {
    @Override
    public RemoteFlowFormDataService create(Throwable cause) {
        return new RemoteFlowFormDataService() {

            @Override
            public R<Boolean> saveOrUpdate(FlowFormData flowFormData, String source) {
                return R.fail("调用保存公共表头服务失败，{}" + cause.getMessage());
            }

            @Override
            public R<Boolean> updateByBId(FlowFormData flowFormData, String source) {
                return R.fail("调用更新公共表头服务失败，{}" + cause.getMessage());
            }

            @Override
            public R<Boolean> deleteByBids(String[] businessIds, String source) {
                return R.fail("调用根据businessId删除公共表头服务失败，{}" + cause.getMessage());
            }
        };
    }
}
