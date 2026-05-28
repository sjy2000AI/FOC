package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单计划行
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoSchdlDto implements Serializable {

    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 销售凭证项目：与行项目行数和项目号一样
     */
    @Alias("ITM_NUMBER")
    private String itmNumber;
    /**
     * 交货计划行号，默认0010
     */
    @Alias("SCHED_LINE")
    private String schedLine;
    /**
     * 计划行日期，不需要传值
     */
    @Alias("REQ_DATE")
    private String reqDate;
    /**
     * 日期类型(日， 星期， 月， 间隔 )，不需要传值
     */
    @Alias("DATE_TYPE")
    private String dateType;
    /**
     * 以销售单位计的订单数量，订单数量，默认1，仅发货有用
     */
    @Alias("REQ_QTY")
    private Double reqQty;
}