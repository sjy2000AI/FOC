package cn.wilmar.invoice.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 红字确认单申请响应类
 */
@Data
public class RedConfirmOrderApplyRes {
    /**
     * 任务ID
     * 发起成功返回任务ID，否则该值为空
     * String（50）
     */
    private String taskId;

    /**
     * 错误结果
     * 发起失败时有值。key 业务单号，value 错误码列表或者错误码信息
     */
    private Map<String, List<String>> failResult;
}
