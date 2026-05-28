package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteHrUserService;
import com.ruoyi.system.api.domain.SysHrUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Hr用户服务
 * @author guofeng5
 */
@Component
public class RemoteHrUserFallbackFactory implements FallbackFactory<RemoteHrUserService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteHrUserFallbackFactory.class);
    @Override
    public RemoteHrUserService create(Throwable throwable) {
        log.error("Hr用户服务调用失败:{}", throwable.getMessage());
        return new RemoteHrUserService()
        {
            /**
             * 通过员工号获取员工主数据
             * @param userId
             * @return
             */
            @Override
            public R<SysHrUser> listByUserId(String userId, String source){
                return R.fail("获取用户失败:" + throwable.getMessage());
            }

            /**
             * 通过公司代码获取智能对账系统配置业务员
             * @param bukrs
             * @return
             */
            @Override
            public R<List<SysHrUser>> listByBukrs(String bukrs, String epmInf, String source) {
                return R.fail("获取用户失败:" + throwable.getMessage());
            }
        };
    }
}