package cn.wilmar.invoice.dto.base;

import lombok.Data;

/**
 * 排序条件类
 */
@Data
public class Sort {

    /**
     * 排序字段
     */
    private String field;

    /**
     * 排序方向：asc-升序，desc-降序
     */
    private String value;
}
