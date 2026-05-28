package cn.wilmar.api.fop.work.factory;

import cn.wilmar.api.fop.work.RemoteFopWorkService;
import cn.wilmar.api.fop.work.domain.FormData;
import cn.wilmar.api.fop.work.domain.vo.DocumentCommitVO;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FOC作业中心api异常处理
 * @date 2024/4/9 15:35
 */
@Slf4j
@Component("fopWorkFallbackFactory")
public class RemoteFopWorkFallbackFactory implements FallbackFactory<RemoteFopWorkService> {
    @Override
    public RemoteFopWorkService create(Throwable throwable) {
        log.error("FOC作业中心跨服务调用失败:{}", throwable.getMessage());
        return new RemoteFopWorkService() {
            @Override
            public R<Long> getTotalNum() {
                return R.fail("获取[当前用户的工单待办总数]服务调用失败！");
            }


            @Override
            public AjaxResult deleteStatus(String userCode) {
                return AjaxResult.error("删除[当前用户的岗位权限]失败");
            }

            @Override
            public AjaxResult revertStatus(String userCode) {
                return AjaxResult.error("恢复[当前用户的岗位权限]失败");
            }

            @Override
            public AjaxResult notifyFocApprove(List<FormData> formData, String source) {
                return AjaxResult.error("调用推送共享中心审核服务失败!");
            }

            @Override
            public AjaxResult remoteCommit(DocumentCommitVO documentCommitVO) {
                return AjaxResult.error("调用远程提交foc单据接口失败!");
            }
        };
    }
}
