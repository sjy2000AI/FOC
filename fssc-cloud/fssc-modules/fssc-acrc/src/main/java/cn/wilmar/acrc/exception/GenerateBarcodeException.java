package cn.wilmar.acrc.exception;

import cn.wilmar.acrc.api.domain.CommCcpHead;

import java.text.MessageFormat;

/**
 * @Description: 生成业务单号异常类
 * @Author: xinpu
 * @Date: 2024-04-10 9:56
 * @Version: v1.0
 **/
public class GenerateBarcodeException extends RuntimeException {
    public GenerateBarcodeException() {
        super();
    }

    public GenerateBarcodeException(String message) {
        super(message);
    }

    public GenerateBarcodeException(CommCcpHead head) {
        super(MessageFormat.format("根据公司编码：{1}生成流程：{0}的业务单号失败！", head.getProcType(), head.getBukrs()));
    }

    public GenerateBarcodeException(String message, Throwable cause) {
        super(message, cause);
    }

    public GenerateBarcodeException(Throwable cause) {
        super(cause);
    }

}
