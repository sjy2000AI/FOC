package cn.wilmar.invoice.dto.base;

import lombok.Data;

/**
 * 通用结果类
 *
 * @param <T> 结果数据类型
 */
@Data
public class Result<T> {

    /**
     * 状态码
     * 1 = 成功，其他为错误码
     * String（20）
     */
    private String code;

    /**
     * 消息
     * String（1024）
     */
    private String message;

    /**
     * 结果数据
     * 泛型类型，非必须
     */
    private T result;

    /**
     * 判断是否成功
     *
     * @return 是否成功
     */
    public boolean isSuccess() {
        return "1".equals(this.code);
    }
}
