package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 业务单号生成表
 * @TableName sys_cfg_barcode
 */
@TableName(value ="sys_cfg_barcode")
@Data
public class SysCfgBarcode implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 公司代码
     */
    private String barcodeCompany;

    /**
     * 流程类型
     */
    private String barcodeType;

    /**
     * 年份
     */
    private String barcodeAnnual;

    /**
     * 月份
     */
    private String barcodeMonth;

    /**
     * 序号
     */
    private Integer barcodeSeq;

    /**
     * 业务单号
     */
    private String barcodeNo;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}