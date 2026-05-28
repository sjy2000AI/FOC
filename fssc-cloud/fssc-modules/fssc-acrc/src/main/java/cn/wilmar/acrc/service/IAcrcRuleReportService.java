package cn.wilmar.acrc.service;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcRuleReportService
 * @Description: 对账规则报表服务类
 * @Author: yangmingrui
 * @CreateAt: 2025-03-22 14:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-22 14:47
 * @Comments: 对账规则报表服务类
 * @version: V1.0
 */
public interface IAcrcRuleReportService {

    /**
     * @MethodName: exportExcelUploadTemplate
     * @Description: 导出客户结算规则报表上传模板
     * @Author: yangmingrui
     * @Date: 2025/3/22 9:59
     * @param: response
     */
    void exportExcelUploadTemplate(HttpServletResponse response, Map<String, MultiVauleFilterVo> filter) throws Exception;

}
