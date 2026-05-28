package cn.wilmar.work.domain.vo;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description: 单据流转节点VO
 * @date 2024/8/9 10:52
 */
@Data
public class DocumentNodeVO {
    // 单据号
    private String documentNumber;

    // 轮次
    private Integer pushTimes;

    // 节点
    private Integer bussNodeId;
}
