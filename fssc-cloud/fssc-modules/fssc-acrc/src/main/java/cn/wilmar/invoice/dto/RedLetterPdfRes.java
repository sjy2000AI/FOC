package cn.wilmar.invoice.dto;

import lombok.Data;

@Data
public class RedLetterPdfRes {
    /**
     * 红字pdf地址
     * 通过该地址可以下载红字信息表/红字确认单压缩包；
     * 若查询的多个红字信息编号/红字确认单存在，则压缩包中会有多个对应的红字信息表/红字确认单pdf文件。
     */
    private String redLetterPdfUrl;
}
