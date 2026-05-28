package cn.wilmar.work.constant;

public class DocumentAuditParseConstants {

    /**
     * path_value表里value字段的长度截取（text:65535）
     * java 一个char占两个字符
     * (65535-1)/2 =32767
     */
    public static final Integer PATH_VALUE_MAX_VALUE_LENGTH = 32767;

    public static final String IMAGE_KEY = "imagekey";

}
