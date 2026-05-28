package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 营销费用表头
 * @date 2025/8/18 13:53
 */
@Data
public class Fssc2ProcessMeHead implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 活动单编号
     */
    private String applyNo;
}
