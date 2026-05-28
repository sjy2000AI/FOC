package cn.wilmar.api.fop.work.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 单据提交VO
 * @date 2024/6/12 14:41
 */
@Data
public class DocumentCommitVO {
    /**
     * 单据号
     * @author kongjie
     */
    String documentNumber;

    /**
     * 推送轮次
     * @author kongjie
     */
    Integer pushTimes;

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

}
