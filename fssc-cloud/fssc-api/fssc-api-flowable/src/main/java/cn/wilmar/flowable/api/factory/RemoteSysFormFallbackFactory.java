package cn.wilmar.flowable.api.factory;

import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: 单据配置外部服务
 * @date 2024/4/12 8:56
 */
@Component
public class RemoteSysFormFallbackFactory implements FallbackFactory<RemoteSysFormService> {

    @Override
    public RemoteSysFormService create(Throwable cause) {
        return new RemoteSysFormService() {

            /**
             * 查询单据ID
             * @param formCode     单据编码(流程类型)
             * @param businessType 业务类型
             * @param source 调用来源
             * @return com.ruoyi.common.core.domain.R<SysForm>
             * @author zhouming
             * @date 2024年6月26日 13:49
             */
            @Override
            public R<Integer> getFormId(String formCode, String businessType, String source) {
                return R.fail("查询单据ID失败：{}" + cause.getMessage());
            }

            @Override
            public R<String> getBussTypeDesc(String businessType, String source) {
                return R.fail("查询业务类型描述失败：{}" + cause.getMessage());
            }

            @Override
            public R<String> getProcTypeDesc(String procType, String source) {
                return R.fail("查询流程类型描述失败：{}" + cause.getMessage());
            }

            /**
             * @param formId 单据ID
             * @param source 来源
             * @return com.ruoyi.common.core.domain.R<FlowCfgOAFieldsVo>
             * @Description 根据单据id获取配置的单据OA字段
             * @author zhouming
             * @date 2024年7月5日 10:02
             */
            @Override
            public R<List<FlowCfgOAFieldsVo>> extractOaField(Integer formId, String source) {
                return R.fail("根据单据id获取配置的单据OA字段服务失败，{}" + cause.getMessage());
            }

        };
    }

}
