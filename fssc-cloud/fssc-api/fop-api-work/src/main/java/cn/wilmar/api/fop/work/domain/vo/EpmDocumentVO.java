package cn.wilmar.api.fop.work.domain.vo;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description: 唯一确定一个epm单据实体
 * @date 2024/6/20 13:22
 */
@Data
public class EpmDocumentVO {
    /**
     * 单据号
     */
    private String documentNumber;

    /**
     * 推送轮次
     */
    private Integer pushTimes;
}
