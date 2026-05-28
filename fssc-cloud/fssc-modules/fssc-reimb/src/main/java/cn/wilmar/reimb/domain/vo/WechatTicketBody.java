package cn.wilmar.reimb.domain.vo;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

/**
 * @author zhouming
 * @version 1.0
 * @description: 企业微信返回的ticket信息
 * @date 2024年11月27日 16:32
 */
@Data
public class WechatTicketBody {

    /**
     * 出错返回码，为0表示成功，非0表示调用失败
     */
    @Alias("errcode")
    private int errorCode;

    /**
     * 返回码提示语
     */
    @Alias("errmsg")
    private String errorMsg;

    /**
     * 获取到的凭证，最长为512字节
     */
    @Alias("ticket")
    private String ticket;

    /**
     * 凭证的有效时间（秒）
     */
    @Alias("expires_in")
    private Long expireIn;
}
