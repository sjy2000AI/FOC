package cn.wilmar.invoice.dto.base;

import lombok.Data;

import java.util.List;

/**
 * 查询响应类
 */
@Data
public class BatchQueryRes<T> {
    /**
     * 数据
     */
    private List<T> data;
    /**
     * 分页信息
     * 非必须
     */
    private Integer total;
    /**
     * 当前页码
     */
    private Integer pageNo;
    /**
     * 每页大小
     */
    private Integer pageSize;
}
