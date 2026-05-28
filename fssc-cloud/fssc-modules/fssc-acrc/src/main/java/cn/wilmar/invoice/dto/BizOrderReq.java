package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

/**
 * 查询源订单请求参数类
 */
@Data
public class BizOrderReq extends BaseReq {

    /**
     * 租户代码
     * 例如：vanke
     */
    private String tenantCode;

    /**
     * 业务订单号
     */
    private String bizOrderNo;

    /**
     * 账户类型
     * 例如：AP/AR
     */
    private String accountType;

    /**
     * 是否返回明细
     * true - 返回 false - 不返回。默认返回
     */
    private String includeDetails;

    /**
     * 返回的头字段
     * 比如：status,bizOrder。自定义最大支持50个字段返回，超过设置会报错。
     * 不设置全部返回
     */
    private String headerFields;

    /**
     * 返回的明细字段
     * 自定义最大支持50个字段返回，超过设置会报错。不设置全部返回
     */
    private String detailFields;

    /**
     * 原单查询标记
     * 默认为：false。这里的原单指已经处于删除状态的原单。查询原单时强制不返回原明细。
     * true：支持查询原单
     * false：不支持查询原单
     */
    private String originalQueryFlag;
}
