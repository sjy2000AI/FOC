package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.CostConfirmTrackingExportDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingQueryDTO;
import cn.wilmar.acrc.domain.dto.CostConfirmTrackingResult;

import javax.servlet.http.HttpServletResponse;

/**
 * 费用确认流程跟进表 Service 接口
 *
 * @author xinpu
 * @date 2026/03/31
 */
public interface ICostConfirmTrackingService {

    /**
     * 分页查询费用确认流程跟进数据
     *
     * @param queryDTO 查询参数（入账日期必填）
     * @return 数据资产接口响应（含 pageNo/pageSize/data）
     */
    CostConfirmTrackingResult pageList(CostConfirmTrackingQueryDTO queryDTO);

    /**
     * 导出费用确认流程跟进表（支持自定义列）
     *
     * @param exportDTO 包含查询条件和自定义列配置
     * @param response  HTTP 响应
     */
    void export(CostConfirmTrackingExportDTO exportDTO, HttpServletResponse response);
}
