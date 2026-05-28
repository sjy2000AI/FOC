package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.util.List;

/**
 * 业务单作废请求参数类
 */
@Data
public class BizOrderCancelReq extends BaseReq {

    /**
     * 业务单账户类型
     */
    private String accountType;

    /**
     * 销方编号
     */
    private String sellerNo;

    /**
     * 购方编号
     */
    private String buyerNo;

    /**
     * 业务单号列表
     */
    private List<String> bizOrderNos;

    /**
     * 备注
     */
    private String remark;
}