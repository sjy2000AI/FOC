package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcManualInvoiceHongqiConfig;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IAcrcManualInvoiceHongqiConfigService extends IService<AcrcManualInvoiceHongqiConfig> {

    /**
     * @MethodName: checkValid
     * @Description: 校验数据有效性
     * @Author: yangmingrui
     * @Date: 2026/1/30 14:45
     * @param: config
     * @return: java.lang.String
     */
    String checkValid(AcrcManualInvoiceHongqiConfig config);
}
