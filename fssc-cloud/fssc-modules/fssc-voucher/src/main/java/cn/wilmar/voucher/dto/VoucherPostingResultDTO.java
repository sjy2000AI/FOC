package cn.wilmar.voucher.dto;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

@Data
public class VoucherPostingResultDTO {
    /**
     * 公司代码
     */
    @Alias("bukrs")
    private String BUKRS;

    /**
     * 凭证年度
     */
    @Alias("doc_year")
    private String DOC_YEAR;

    /**
     * 消息内容
     */
    @Alias("message")
    private String MESSAGE;

    /**
     * 状态 (S表示成功)
     */
    @Alias("status")
    private String STATUS;

    /**
     * 接口ID/业务标识
     */
    @Alias("intid")
    private String INTID;

    /**
     * 扩展备注字段1
     */
    @Alias("znote_ext1")
    private String ZNOTE_EXT1;

    /**
     * 扩展备注字段2
     */
    @Alias("znote_ext2")
    private String ZNOTE_EXT2;

    /**
     * 扩展备注字段3
     */
    @Alias("znote_ext3")
    private String ZNOTE_EXT3;

    /**
     * 扩展备注字段
     */
    @Alias("znote_ext")
    private String ZNOTE_EXT;

    /**
     * 凭证编号
     */
    @Alias("doc_number")
    private String DOC_NUMBER;
}
