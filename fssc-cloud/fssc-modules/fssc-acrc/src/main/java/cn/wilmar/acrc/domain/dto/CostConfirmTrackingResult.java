package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.vo.CostConfirmTrackingVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 费用确认流程跟进表 — 数据资产接口响应包装类
 * 响应结构：{ pageNo, pageSize, data: [...], total? }
 * 当 URL 参数 showTotal=true 时，接口返回 total 字段
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "CostConfirmTrackingResult", description = "费用确认流程跟进表接口响应")
public class CostConfirmTrackingResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 当前页码 */
    @ApiModelProperty(value = "当前页码")
    private Integer pageNo;

    /** 每页数量 */
    @ApiModelProperty(value = "每页数量")
    private Integer pageSize;

    /** 数据列表，字段名固定为 data（非 rows） */
    @ApiModelProperty(value = "数据列表")
    private List<CostConfirmTrackingVO> data;

    /** 总记录数（资产接口可能不返回，需后端填充） */
    @ApiModelProperty(value = "总记录数")
    private Long total;
}
