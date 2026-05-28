package cn.wilmar.invoice.dto.base;

import lombok.Data;

import java.util.List;

/**
 * 查询请求参数类
 */
@Data
public class BatchQueryReq extends BaseReq {
    /**
     * 条件集合
     * 是必须的，但可以为空集合
     */
    private List<WhereCondition> conditions;

    /**
     * 分页信息
     * 非必须
     */
    private Page page;

    /**
     * 排序信息
     * 非必须，但可以为空集合
     */
    private List<Sort> sorts;
}
