package cn.wilmar.diff.api;

import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import cn.wilmar.diff.api.factory.RemoteDiffFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;


/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.api
 * @InterfaceName: RemoteDiffService
 * @Description: 对账差异处睆远程朝务类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-27 9:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-27 9:47
 * @Comments: 对账差异处睆远程朝务类
 * @version: V1.0
 */
@FeignClient(contextId = "remoteDiffService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteDiffFallbackFactory.class)
public interface RemoteDiffService {


    /**
     * @MethodName: handleInventoryWsResponse
     * @Description: 处睆盘盈亝WS哝应
     * @Author: yangmingrui
     * @Date: 2024/3/27 9:44
     * @param: sapIdocStatusList
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @PostMapping("/inventory/wsResult")
    R<Boolean> handleInventoryWsResponse(
            @RequestBody List<SapIdocStatusData> sapIdocStatusList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @Description 查询价差可关联价策
     * @param filter
     * @param source
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.diff.api.domain.MdmKmisPs>>
     * @Author xinpu
     * @Date 2024-04-19 9:01
     */
    @PostMapping("/kmisMasterData/spreadPs")
    R<List<MdmKmisPs>> searchSpreadPriceStrategy(@RequestBody SpreadPsFilterVo filter,
                                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
