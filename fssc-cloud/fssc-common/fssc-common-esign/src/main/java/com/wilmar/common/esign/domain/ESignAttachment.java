package com.wilmar.common.esign.domain;

import lombok.Data;

/**
 * esign附件信息
 * @author zhouming
 * @date: 2025年4月19日 16:17
 */
@Data
public class ESignAttachment {
    /**
     * 文件唯一标识
     */
    private String fileKey;
    /**
     * 文件名
     */
    private String fileName;

}
