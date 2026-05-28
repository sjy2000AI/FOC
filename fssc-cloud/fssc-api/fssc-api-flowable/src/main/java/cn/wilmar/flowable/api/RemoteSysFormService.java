package cn.wilmar.flowable.api;

import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.api.factory.RemoteSysFormFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: 单据配置外部服务
 * @date 2024年6月26日 13:49
 */
@FeignClient(contextId = "RemoteSysFormService", value = ServiceNameConstants.FLOW_SERVICE, fallbackFactory = RemoteSysFormFallbackFactory.class)
public interface RemoteSysFormService {

    /**
     * 查询单据ID
     *
     * @param formCode     单据编码(流程类型)
     * @param businessType 业务类型
     * @return com.ruoyi.common.core.domain.R<SysForm>
     * @author zhouming
     * @date 2024年6月26日 13:49
     */
    @GetMapping("/form/getFormId")
    R<Integer> getFormId(@RequestParam(value = "formCode") String formCode,
                         @RequestParam(value = "businessType", required = false) String businessType,
                         @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据业务类型查询业务类型描述
     *
     * @param businessType 业务类型ID
     * @param source       调用源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author zhanliangliang
     * @date 2024/7/10 11:18
     */
    @GetMapping("/form/bussTypeDesc/{businessType}")
    R<String> getBussTypeDesc(@PathVariable(value = "businessType") String businessType,
                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @Description 根据流程类型编码查询流程类型描述
     * @param procType 流程类型编码
     * @param source 调用源
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @author xinpu
     * @date 2024-07-12 16:56
     */
    @GetMapping("/form/procTypeDesc/{procType}")
    R<String> getProcTypeDesc(@PathVariable(value = "procType") String procType,
                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     *
     * @Description 根据单据id获取配置的单据OA字段
     * @param formId 单据ID
     * @return com.ruoyi.common.core.domain.R<FlowCfgOAFieldsVo>
     * @author zhouming
     * @date 2024年7月5日 10:02
     */
    @GetMapping("/form/extract/{formId}/oa/fields")
    R<List<FlowCfgOAFieldsVo>> extractOaField(@PathVariable(value = "formId") Integer formId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
