package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.DicDataDto;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: ICfgCreditInvoiceService
 * @Description: 红字发票配置表服务接口
 * @Author: yangmingrui
 * @CreateAt: 2025-11-07 13:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-07 13:22
 * @Comments: 红字发票配置表服务接口
 * @version: V1.0
 */
public interface ICfgCreditInvoiceService {

    /**
     * @MethodName: pageInitData
     * @Description: 初始化下拉选项
     * @Author: yangmingrui
     * @Date: 2025/11/7 13:25
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>
     */
    Map<String, List<DicDataDto>> pageInitData();
}
