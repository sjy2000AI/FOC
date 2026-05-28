package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 发票创建和冲销入参
 * @Author: xinpu
 * @Date: 2024-02-28 15:36
 * @Version: v1.0
 **/
@NoArgsConstructor
@Data
public class YhInvoiceInputDto implements Serializable {

    /**
     * 事务代码：创建传vf01，冲销传vf11
     */
    @Alias("TCODE")
    private String tcode;
    /**
     * 公司间出具发票：公司间发票就给X，不是就给空
     */
    @Alias("ALLEI")
    private String allei;
    /**
     * itVbeln
     */
    @Alias("IT_VBELN")
    private List<YhInvoiceVbelnDto> itVbeln;
}