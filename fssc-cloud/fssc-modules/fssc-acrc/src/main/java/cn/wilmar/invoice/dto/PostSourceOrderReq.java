package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.util.List;

/**
 * 查询请求参数类
 */
@Data
public class PostSourceOrderReq extends BaseReq {

    /**
     * 租户代码
     * 例如：vanke
     */
    private String tenantCode = "wilmar";

    /**
     * 业务订单号
     */
    private String bizOrderNo;

    /**
     * 业务订单号列表，最多50个
     */
    private List<String> bizOrderNos;

    /**
     * 账户类型
     * 例如：AR
     */
    private String accountType = "AR";

    /**
     * 是否返回明细
     * true - 返回 false - 不返回。默认返回
     */
    private String includeDetails;
}
