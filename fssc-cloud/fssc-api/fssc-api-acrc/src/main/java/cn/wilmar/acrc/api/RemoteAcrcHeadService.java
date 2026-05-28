package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.api.factory.RemoteAcrcHeadFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 对账和差异处理表头外部服务
 * @Author: xinpu
 * @Date: 2023-12-27 09:56
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteAcrcHeadService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteAcrcHeadFallbackFactory.class)
public interface RemoteAcrcHeadService {
    /**
     * @param head   表头数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 创建表头数据
     * @Author xinpu
     * @Date 2024/1/10 11:13
     */
    @PostMapping("/head")
    R<Boolean> createHead(@RequestBody CommCcpHead head, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param businessId 业务单号
     * @param source     请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @description 根据业务单号删除表头
     * @author xinpu
     * @date 2024/1/10 11:13
     */
    @DeleteMapping("/head")
    R<Boolean> deleteHead(@RequestParam(value = "businessId") String businessId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param head   表头数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @description 更新表头数据
     * @author xinpu
     * @date 2024/1/10 11:14
     */
    @PutMapping("/head")
    R<Boolean> updateHead(@RequestBody CommCcpHead head, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @param businessId 业务单号
     * @param source     请求来源
     * @return com.ruoyi.common.core.domain.R<cn.wilmar.acrc.api.domain.CommCcpHead>
     * @description 查询表头数据
     * @author xinpu
     * @date 2024/1/10 11:14
     */
    @GetMapping("/head/{businessId}")
    R<CommCcpHead> searchHeadByBusinessId(@PathVariable("businessId") String businessId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 查询开票要求和业务订单号列表
     *
     * @param businessId 业务单号
     * @param source     来源
     * @return R
     */
    @GetMapping("/head/getRequireAndBizOrderList")
    R<InvoiceRequireDTO> getRequireAndBizOrderList(@RequestParam("businessId") String businessId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
