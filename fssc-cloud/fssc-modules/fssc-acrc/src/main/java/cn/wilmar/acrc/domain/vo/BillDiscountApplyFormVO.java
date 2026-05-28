package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 票折流程查询活动单or基本促销费申请单VO
 * @date 2025/8/21 10:00
 */
@Data
public class BillDiscountApplyFormVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申请单号(活动单or基本促销费申请单)
     */
    private String applyNo;
    /**
     * 明细单号
     */
    private String applyDetailNo;
    /**
     * 费用投入小类
     */
    private String littleClassId;

    /**
     * 费用投入小类描述
     */
    private String littleClassTxt;

    /**
     * 销售组织
     */
    private String salesOrg;
    /**
     * 事业部
     */
    private String bu;
    /**
     * 客户系统
     */
    private String system;
    /**
     * 客户系统描述
     */
    private String systemTxt;

}
