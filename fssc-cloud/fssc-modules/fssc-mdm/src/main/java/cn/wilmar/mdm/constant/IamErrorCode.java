package cn.wilmar.mdm.constant;

public enum IamErrorCode {
    /**
     * 执行成功
     */
    SUCCESS(1000, "成功"),
    /**
     * 错误
     */
    INTER_ERROR(9999, "服务器内部异常"),
    SIGN_CHECK_ERROR(9015, "签名校验异常"),
    TIMESTAMP_ERROR(9033, "时间戳校验异常"),
    CONTENT_EMPTY_ERROR(3011, "内容主体为空"),
    SECRET_KEY_ERROR(3012, "密钥格式错误"),
    SECRET_DECODE_ERROR(3013, "密文解密异常"),
    CONTENT_ENCODE_ERROR(3014, "内容加密异常"),
    REQUEST_SERVER_ERROR(3015, "API请求异常"),

    //不允许操作
    ERR_9006(3016, "同步数据为空");

    public int code;
    public String msg;

    IamErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getStrCode() {
        return code + "";
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

}
