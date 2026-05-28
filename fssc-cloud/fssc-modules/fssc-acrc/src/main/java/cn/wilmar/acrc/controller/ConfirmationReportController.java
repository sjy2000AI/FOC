package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import cn.wilmar.acrc.service.IAcrcFormConfirmationService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: ConfirmationReportController
 * @Description: 询证函跟进报表接口服务Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-04-22 17:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-22 17:47
 * @Comments: 询证函跟进报表接口服务Controller
 * @version: V1.0
 */
@Api(tags = "询证函跟进报表接口服务")
@Slf4j
@RestController
@RequestMapping("/confirmation/report")
public class ConfirmationReportController extends BaseController {

    private final IAcrcFormConfirmationService confirmationService;

    @Autowired
    public ConfirmationReportController(IAcrcFormConfirmationService confirmationService) {
        this.confirmationService = confirmationService;
    }

    /**
     * @MethodName: list
     * @Description: 询证函跟进报表
     * @Author: yangmingrui
     * @Date: 2025/4/23 14:11
     * @param: confirmationReportVO
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.dto.ConfirmationReportDTO>>
     */
    @ApiOperation(value = "询证函跟进报表")
    @PostMapping("/list")
    public R<List<ConfirmationReportDTO>> list(ConfirmationReportVO confirmationReportVO) {
        return R.ok(confirmationService.queryConfirmationReport(confirmationReportVO));
    }

    /**
     * @MethodName: export
     * @Description: 导出询证函跟进报表
     * @Author: yangmingrui
     * @Date: 2025/4/23 14:20
     * @param: response
     * @param: confirmationReportVO
     */
    @ApiOperation(value = "导出询证函跟进报表")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody ConfirmationReportVO confirmationReportVO) {
        List<ConfirmationReportDTO> list = confirmationService.queryConfirmationReport(confirmationReportVO);
        if (CollUtil.isEmpty(list)) {
            throw new ServiceException("数据为空，无需导出！");
        }
        ExcelUtil<ConfirmationReportDTO> util = new ExcelUtil<>(ConfirmationReportDTO.class);
        util.exportExcel(response, list, "询证跟进报表");
    }
}
