package cn.wilmar.work.domain.vo;

import cn.wilmar.work.domain.ApprovalScore;
import lombok.Data;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 走内嵌版界面的提交实体vo
 * @date 2024/6/12 14:49
 */
@Data
public class CommitVO {
    /**
     * 是否通过
     * @author kongjie
     */
    private Boolean isPass;

    /**
     * 审批意见
     * @author kongjie
     */
    private String opinion;

    /**
     * 扣分列表
     * @author kongjie
     */
    private List<ApprovalScore> scoreList;
}
