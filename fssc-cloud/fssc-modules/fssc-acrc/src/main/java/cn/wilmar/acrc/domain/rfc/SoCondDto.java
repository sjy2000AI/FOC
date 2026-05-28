package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单价格数据
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoCondDto implements Serializable {

    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 条件项目号
     */
    @Alias("ITM_NUMBER")
    private String itmNumber;
    /**
     * 条件类型，固定PR01
     */
    @Alias("COND_TYPE")
    private String condType;
    /**
     * 定价比率，数值，净价：折前含税金额
     */
    @Alias("COND_VALUE")
    private Double condValue;
    /**
     * 条件单位：销售单位
     */
    @Alias("COND_UNIT")
    private String condUnit;
    /**
     * 条件定价单位，销售数量：默认1
     */
    @Alias("COND_P_UNT")
    private Integer condPunt;
    /**
     * 货币码
     */
    @Alias("CURRENCY")
    private String currency;
    /**
     * 条件计算类型，A：百分比  C：数量：固定：C
     */
    @Alias("CALCTYPCON")
    private String calctypcon;
}