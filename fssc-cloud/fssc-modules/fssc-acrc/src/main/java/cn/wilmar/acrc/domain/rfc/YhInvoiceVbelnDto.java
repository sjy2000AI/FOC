package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description: 发票创建冲销数据
 * @Author: xinpu
 * @Date: 2024-02-28 15:38
 * @Version: v1.0
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class YhInvoiceVbelnDto implements Serializable {
    /**
     * CCP单据号
     */
    @Alias("CCPID")
    private String ccpid;
    /**
     * CCP流程类型
     */
    @Alias("PROC_TYPE")
    private String procType;
    /**
     * 销售和分销凭证号
     */
    @Alias("VBELN")
    private String vbeln;
    /**
     * 开票凭证
     */
    @Alias("VBELN_NEW")
    private String vbelnNew;
    /**
     * 凭证中的过帐日期
     */
    @Alias("BUDAT")
    private String budat;
    /**
     * 消息类型: S 成功,E 错误,W 警告,I 信息,A 中断
     */
    @Alias("STATUS")
    private String status;
    /**
     * 消息文本
     */
    @Alias("MESSAGE")
    private String message;
}