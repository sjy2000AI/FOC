package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 物料计量单位ZSGMM018
 * @TableName mdm_sap_material_unit
 */
@TableName(value ="mdm_sap_material_unit")
@Data
public class MdmSapMaterialUnit implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料编号
     */
    private String matnr;

    /**
     * 毛重
     */
    private BigDecimal brgew;

    /**
     * 重量单位
     */
    private String gewei;

    /**
     * 业务量
     */
    private BigDecimal volum;

    /**
     * 体积单位
     */
    private String voleh;

    /**
     * 长度
     */
    private BigDecimal laeng;

    /**
     * 宽度
     */
    private BigDecimal breit;

    /**
     * 高度
     */
    private BigDecimal hoehe;

    /**
     * 长度/宽度/高度的尺寸单位
     */
    private String meabm;

    /**
     * 帐面库存单位的可选计量单位
     */
    private String meinh;

    /**
     * 基本计量单位转换分子
     */
    private String umrez;

    /**
     * 转换为基本计量单位的分母
     */
    private String umren;

    /**
     * 国际文件号(ean/upc)
     */
    private String ean11;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}