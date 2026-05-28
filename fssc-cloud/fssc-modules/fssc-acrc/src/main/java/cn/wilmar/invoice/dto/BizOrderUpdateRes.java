package cn.wilmar.invoice.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 业务订单更新请求类
 */
@Data
public class BizOrderUpdateRes {
    /**
     * 失败返回
     * key 业务号，value 是错误码集合
     */
    private Map<String, List<String>> failResult;

    /**
     * 成功返回
     * 业务单号列表
     */
    private List<String> successResult;
}
