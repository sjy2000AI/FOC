package cn.wilmar.api.fop.work;

import cn.wilmar.api.fop.work.domain.FormData;
import cn.wilmar.api.fop.work.domain.vo.DocumentCommitVO;
import cn.wilmar.api.fop.work.factory.RemoteFopWorkFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FOC作业中心api
 * @date 2024/4/9 15:30
 */
@FeignClient(contextId = "FopWorkService", value = ServiceNameConstants.FOP_WORK, fallbackFactory = RemoteFopWorkFallbackFactory.class)
public interface RemoteFopWorkService {
    /**
     * 获取非作业待办的待办总数
     * @author kongjie
     */
    @GetMapping("/worklist/totalNum")
    R<Long> getTotalNum();

    /**
     * 业务单据推送FOC进行共享审批
     *
     * @param formData 单据数据
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2024/4/9 15:44
     */
    @PostMapping("/epmpending/epm30")
    AjaxResult notifyFocApprove(@RequestBody List<FormData> formData, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 远程提交foc单据
     * @author kongjie
     */
    @PostMapping("/epmpending/remoteCommit")
    AjaxResult remoteCommit(@RequestBody DocumentCommitVO documentCommitVO);

    /**
     * 联表删除对应work权限
     * @author lujunda
     */
    @PostMapping("/DocumenSpilit/deleteStatus/{userCode}")
    AjaxResult deleteStatus(@PathVariable("userCode")String userCode);

    /**
     * 联表恢复对应work权限
     * @author lujunda
     */
    @PostMapping("/DocumenSpilit/revertStatus/{userCode}")
    AjaxResult revertStatus(@PathVariable("userCode")String userCode);
}
