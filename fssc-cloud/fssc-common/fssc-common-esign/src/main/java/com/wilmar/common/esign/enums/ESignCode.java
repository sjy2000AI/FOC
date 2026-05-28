package com.wilmar.common.esign.enums;

public enum ESignCode {
    SUCCESS(0, "正常"),
    FILE_NOT_PDF(1430524, "文件必须是pdf格式")
    ;

    private final Integer code;
    private final String info;

    ESignCode(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }

}
