package cn.wilmar.work.domain;

public class QRInfoResp {
    private int code;
    private String msg;
    private String data;
    private String base64;

    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
    public String getData() {
        return data;
    }
    public void setData(String data) {
        this.data = data;
    }

    public static QRInfoResp ok() {
        return restResult("", 200, "操作成功");
    }

    public static QRInfoResp fail() {
        return restResult("", 500, "操作失败");
    }

    public static QRInfoResp fail(String msg) {
        return restResult("", 500, msg);
    }

    public String getBase64() {
        return base64;
    }

    public void setBase64(String base64) {
        this.base64 = base64;
    }

    private static QRInfoResp restResult(String data, int code, String msg) {
        QRInfoResp apiResult = new QRInfoResp();
        apiResult.setCode(code);
        apiResult.setData(data);
        apiResult.setMsg(msg);
        return apiResult;
    }
}
