package cn.wilmar.invoice.dto.base;

import lombok.Data;

/**
 * 分页信息类
 */
@Data
public class Page {

    /**
     * 当前页码
     */
    private Integer pageNo;

    /**
     * 每页大小
     */
    private Integer pageSize;
}
