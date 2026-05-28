package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteAcrcFormRuleService;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.api.factory
 * @className: RemoteAcrcFormRuleFallbackFactory
 * @description: 智能对账系统配置跨服务调用
 * @author: guofeng5
 * @createAt: 2024-01-15 16:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-15 16:03
 * @comments: 智能对账系统配置跨服务调用
 * @version: V1.0
 */
@Component
public class RemoteAcrcFormRuleFallbackFactory implements FallbackFactory<RemoteAcrcFormRuleService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteAcrcFormRuleFallbackFactory.class);

    @Override
    public RemoteAcrcFormRuleService create(Throwable throwable) {
        log.error("智能对账系统配置跨服务调用失败:{}", throwable.getMessage());
        return new RemoteAcrcFormRuleService() {
            @Override
            public R<AcrcRuleForm> acrcRuleByKey(String salesOrg, String bu, String customer, String source) {
                return R.fail("智能对账系统配置跨服务调用失败");
            }

            @Override
            public R<List<AcrcFormRuleBasis>> queryRuleBasis(List<String> salesOrgList, String source) {
                return R.fail("根据销售组织智能对账系统配置跨服务调用失败");
            }

            @Override
            public R<String> approveFinish(String businessId, String source) {
                return R.fail("按业务单号更新智能对账系统配置数据状态为已完成，同步将数据推送至SAP跨服务调用失败");
            }

        };
    }
}