package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingExportDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingQueryDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingResult;
import cn.wilmar.acrc.domain.vo.CostConfirmTrackingVO;
import cn.wilmar.acrc.service.ICostConfirmTrackingService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 费用确认流程跟进表 Controller
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Api(tags = "费用确认流程跟进表")
@RestController
@Slf4j
@RequestMapping("/costConfirmTracking")
public class CostConfirmTrackingController extends BaseController {

    private final ICostConfirmTrackingService costConfirmTrackingService;

    @Autowired
    public CostConfirmTrackingController(ICostConfirmTrackingService costConfirmTrackingService) {
        this.costConfirmTrackingService = costConfirmTrackingService;
    }

    /**
     * 分页查询费用确认流程跟进表
     */
    @ApiOperation(value = "分页查询费用确认流程跟进表", httpMethod = "POST")
    @PostMapping("/pageList")
    public TableDataInfo<CostConfirmTrackingVO> pageList(@RequestBody CostConfirmTrackingQueryDTO queryDTO) {
        TableDataInfo<CostConfirmTrackingVO> res = new TableDataInfo<>();
        res.setPageNo(queryDTO.getPageNum());
        res.setPageSize(queryDTO.getPageSize());
        CostConfirmTrackingResult result = costConfirmTrackingService.pageList(queryDTO);
        if (result != null && CollUtil.isNotEmpty(result.getData())) {
            res.setRows(result.getData());
            // 使用接口返回的 total（仅第1页有值，其他页为 null）
            if (result.getTotal() != null) {
                res.setTotal(result.getTotal());
            }
            // 非第1页且 total 为 null 时，不设置 total（保持 null），由前端处理
        }
        return res;
    }

    /**
     * 导出费用确认流程跟进表（自定义字段）
     */
    @ApiOperation(value = "导出费用确认流程跟进表", httpMethod = "POST")
    @PostMapping("/export")
    public void export(@RequestBody CostConfirmTrackingExportDTO exportDTO, HttpServletResponse response) {
        costConfirmTrackingService.export(exportDTO, response);
    }
}
