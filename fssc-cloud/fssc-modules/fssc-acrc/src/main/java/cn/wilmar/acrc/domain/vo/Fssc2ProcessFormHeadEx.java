package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 个性化表头信息
 * @date 2025/8/18 13:52
 */
@Data
public class Fssc2ProcessFormHeadEx implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 营销费用表头个性化字段
     */
    private Fssc2ProcessMeHead meHead;
}
