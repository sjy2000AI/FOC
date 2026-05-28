package cn.wilmar.acrc.enums;

import com.ruoyi.common.core.utils.MessageUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * <p>Project:cn.wilmar.acrc <p>
 * <p>Module:fssc-acrc <p>
 * <p>Description:异常编号枚举类 <p>
 * @author zhoum
 * @date 2024年12月19日 15:49
 */
public enum AcrcExCodeEnum {

    E_BATCH_NO_NULL("E_BATCH_NO_NULL", "对账批次号为空！");

    private final String code;
    private final String message;

    AcrcExCodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取消息
     * @param args 消息内容参数
     * @return
     */
    public String getMsg(String... args) {
        String msg = MessageUtil.getMessageParam(code, args);
        if (StringUtils.isNotEmpty(msg)) {
            return msg;
        }

        return message;
    }

}
