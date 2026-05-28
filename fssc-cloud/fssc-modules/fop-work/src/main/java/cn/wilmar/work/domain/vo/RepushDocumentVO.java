package cn.wilmar.work.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author kongjie
 * @version 1.0
 * @description: 重推epm补数据用的vo
 * @date 2024/6/13 13:20
 */
@Data
public class RepushDocumentVO {
    /**
     * 开始时间
     * @author kongjie
     */
    private Date startDate;

    /**
     * 结束时间
     * @author kongjie
     */
    private Date endDate;
}
