package cn.wilmar.diff.api;

import cn.wilmar.diff.api.domain.DiffFormMatchUpdate;
import cn.wilmar.diff.api.domain.vo.MatchVo;
import cn.wilmar.diff.api.factory.RemoteMatchFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @Description: 对账和差异处理表头外部服务
 * @Author: xinpu
 * @Date: 2023-12-27 09:56
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteMatchService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteMatchFallbackFactory.class)
public interface RemoteMatchService {
    /**
     * @param data   无法匹配流程单据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 生成无法匹配流程单据
     * @Author xinpu
     * @Date 2024-01-22 9:56
     */
    @PostMapping("/match/form")
    R<Boolean> createForm(@RequestBody MatchVo data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param data   待更新数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 新增待更新数据
     * @Author xinpu
     * @Date 2024-01-22 9:59
     */
    @PostMapping("/match/handleUpdateData")
    R<Boolean> addUpdateData(@RequestBody ValidateList<DiffFormMatchUpdate> data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
