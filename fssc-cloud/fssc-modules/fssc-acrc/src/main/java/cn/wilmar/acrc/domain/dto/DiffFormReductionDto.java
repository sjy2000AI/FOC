package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import cn.wilmar.acrc.domain.DiffFormReductionHead;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 扣费差异流程DTO
 * @date 2025/7/19 16:36
 */
@Data
public class DiffFormReductionDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公共表头
     */
    private CommCcpHead commCcpHead;

    /**
     * 扣费差异抬头表
     */
    @NotNull
    private DiffFormReductionHead reductionHead;

    /**
     * 错扣差异明细表
     */
    private List<DiffFormReductionDetail> incorrectReductionDetails;
    
    /**
     * 暂扣差异明细表
     */
    private List<DiffFormReductionDetail> tempReductionDetails;

}
