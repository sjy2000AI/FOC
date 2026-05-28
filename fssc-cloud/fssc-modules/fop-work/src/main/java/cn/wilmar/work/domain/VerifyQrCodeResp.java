package cn.wilmar.work.domain;

public class VerifyQrCodeResp {
    private String code;
    private String msg;
    private String data;



    public String getCode() {
        return code;
    }
    public void setCode(String code) {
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

    public static VerifyQrCodeResp ok() {
        return restResult("", "200", "操作成功");
    }

    public static VerifyQrCodeResp fail() {
        return restResult("", "500", "操作失败");
    }

    public static VerifyQrCodeResp fail(String msg) {
        return restResult("", "500", msg);
    }

    private static VerifyQrCodeResp restResult(String data, String code, String msg) {
        VerifyQrCodeResp apiResult = new VerifyQrCodeResp();
        apiResult.setCode(code);
        apiResult.setData(data);
        apiResult.setMsg(msg);
        return apiResult;
    }

    public static VerifyQrCodeResp initialized() {
        // 这里设置初始化的状态码、消息和数据
        // 例如，状态码可以设置为一个表示初始化的特定值，消息可以是默认的初始化消息
        return restResult("", " ", "初始化状态");
    }
}
