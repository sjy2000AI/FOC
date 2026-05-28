package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class BizOrderRelRedConfirmOrderReq extends BaseReq {

    /**
     * 业务单一对多红字信息
     * 1个业务单，最多可以匹配5个红字信息
     * bizOrderToRedLetters
     * key 为业务单号 value 为红字确认单号
     */
    private Map<String, List<String>> bizOrderToRedLetters;

    /**
     * 红字信息一对多业务单
     * redLetterToBizOrders
     * key 为红字确认单号 value 为业务单号
     */
    private Map<String, List<String>> redLetterToBizOrders;

    /**
     * 销方税号
     */
    private String sellerTaxNo;
}
