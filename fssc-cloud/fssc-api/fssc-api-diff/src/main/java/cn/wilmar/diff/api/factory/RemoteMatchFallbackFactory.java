package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteMatchService;
import cn.wilmar.diff.api.domain.DiffFormMatchUpdate;
import cn.wilmar.diff.api.domain.vo.MatchVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: 无法匹配流程外部服务降级处理
 * @Author: xinpu
 * @Date: 2024-01-22 9:48
 * @Version: v1.0
 **/
@Component
public class RemoteMatchFallbackFactory implements FallbackFactory<RemoteMatchService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteMatchFallbackFactory.class);

    @Override
    public RemoteMatchService create(Throwable throwable) {
        log.error("无法匹配流程服务调用失败:{}", throwable.getMessage());

        return new RemoteMatchService() {

            @Override
            public R<Boolean> createForm(MatchVo data, String source) {
                return R.fail("生成无法匹配流程单据失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> addUpdateData(ValidateList<DiffFormMatchUpdate> data, String source) {
                return R.fail("新增待更新数据失败:" + throwable.getMessage());
            }
        };
    }
}
