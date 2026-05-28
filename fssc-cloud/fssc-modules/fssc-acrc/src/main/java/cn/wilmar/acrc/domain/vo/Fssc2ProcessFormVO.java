package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 创建EPM2.0流程表单参数
 * @date 2025/8/18 13:37
 */
@Data
public class Fssc2ProcessFormVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 来源系统
     */
    private String sourceSystem;
    /**
     * 操作类型：0-发起草稿；1-发起流程；3-删除(草稿删除，退回原系统则作废);9-更新表单信息
     */
    private String operationType;
    /**
     * EPM单号
     */
    private String businessId;
    /**
     * 通用单据抬头数据
     */
    private Fssc2ProcessFormHead formHead;
    /**
     * 个性化抬头字段
     */
    private Fssc2ProcessFormHeadEx additionalHead;
    /**
     * 付款明细
     */
    private List<Fssc2ProcessPayment> paymentDetail;
    /**
     * 单据明细(动态节点)
     */
    private Fssc2ProcessFormDetail formDetail;
}
