package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.factory.RemoteFopWorkFallbackFactory;
import com.ruoyi.system.api.factory.RemoteUserFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;


/**
 *  fop-work远程调用
 * @author KongJie
 */
@FeignClient(contextId = "RemoteFopWorkService", value = ServiceNameConstants.FOP_WORK)
public interface RemoteFopWorkService {
    /**
     * 统计非作业待办条数
     * @author kongjie
     */
    @GetMapping("/worklist/totalNum")
    public R<Long> getTotalNum();
}
