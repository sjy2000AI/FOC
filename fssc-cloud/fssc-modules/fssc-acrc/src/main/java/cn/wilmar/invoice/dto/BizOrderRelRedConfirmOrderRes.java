package cn.wilmar.invoice.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class BizOrderRelRedConfirmOrderRes {
    /**
     * 失败返回
     * key: 业务主键号，value: 错误码集合
     */
    private Map<String, List<String>> failResult;

    /**
     * 成功集合
     */
    private List<String> successResult;
}
