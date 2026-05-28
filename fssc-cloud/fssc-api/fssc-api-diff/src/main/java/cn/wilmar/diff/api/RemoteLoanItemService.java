package cn.wilmar.diff.api;

import cn.wilmar.diff.api.factory.RemoteLoanItemFallbackFactory;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Description: 借贷项远程服务
 * @Author: xinpu
 * @Date: 2024-03-26 17:41
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteLoanItemService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteLoanItemFallbackFactory.class)
public interface RemoteLoanItemService {
    /**
     * @param data 回写消息数据
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 回写借贷项和系统发票创建结果
     * @Author xinpu
     * @Date 2024-03-26 17:44
     */
    @PutMapping("/loanItem/yhso")
    R<Boolean> writeBackLoanData(@RequestBody List<?> data);

    /**
     * @param data 回写消息数据
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 回写系统发票创建结果
     * @Author xinpu
     * @Date 2024-03-26 17:47
     */
    @PutMapping("/loanItem/invoice")
    public R<Boolean> writeBackInvoiceData(@RequestBody @Validated List<?> data);
}
