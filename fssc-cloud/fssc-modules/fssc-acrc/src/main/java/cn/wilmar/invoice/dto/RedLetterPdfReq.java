package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

/**
 * 红字信息相关参数类
 */
@Data
public class RedLetterPdfReq extends BaseReq {

    /**
     * 红字信息表编号
     * 多个redLetterNumber之间使用英文逗号分隔，红字信息编号数目最多50个
     */
    private String redLetterNumber;

    /**
     * 生成模式
     * 0 全部合并 1 按照销方公司拆分 2 按购方公司拆分
     */
    private String generateModel;

    /**
     * 红字类型
     * 1 - 红字信息表
     * 2 - 红字确认单
     * 默认为：1。
     */
    private String type;

}
