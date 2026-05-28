package com.ruoyi.file.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 文件服务的常量类
 * @date 2024/1/8 15:46
 */
public class FileConstants {

    public static final String S3_ROOT_FILE_PATH = "FSSC3.0";

    public static final String FILE_URL_PARAM_SUFFIX = "?fileKey=";

    private FileConstants() {
        throw new IllegalStateException("Utility class");
    }
}
