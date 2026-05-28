package com.wilmar.common.esign.domain;

import cn.wilmar.file.api.domain.FileFormInfo;
import lombok.Data;

@Data
public class ESignFormInfo {
    //
    private String formId;
    //要签署文件信息
    private FileFormInfo fileInfo;
}
