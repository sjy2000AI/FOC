package cn.wilmar.flowable.api;

import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.factory.RemoteFlowFormDataFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程公共表单数据的外部调用
 * @date 2024/4/14 9:51
 */
@FeignClient(contextId = "remoteFlowFormDataService", value = ServiceNameConstants.FLOW_SERVICE, fallbackFactory = RemoteFlowFormDataFallbackFactory.class)
public interface RemoteFlowFormDataService {

    /**
     * 保存or更新公共表头信息
     *
     * @param flowFormData
     * @param source
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @author: zhanliangliang
     * @time: 2024/4/14 10:01
     */
    @PostMapping("/flow-form-data/saveOrUpdate")
    public R<Boolean> saveOrUpdate(@RequestBody FlowFormData flowFormData, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 按照业务单号更新数据
     *
     * @param flowFormData
     * @param source
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @author: zhanliangliang
     * @time: 2024/4/14 10:01
     */
    @PutMapping("/flow-form-data/updateByBId")
    public R<Boolean> updateByBId(@RequestBody FlowFormData flowFormData, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据业务单号删除数据
     *
     * @param businessIds 业务单号数组
     * @param source
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @author: zhanliangliang
     * @time: 2024/4/21 10:35
     */
    @DeleteMapping("/flow-form-data/deleteByBids/{businessIds}")
    public R<Boolean> deleteByBids(@PathVariable("businessIds") String[] businessIds, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
