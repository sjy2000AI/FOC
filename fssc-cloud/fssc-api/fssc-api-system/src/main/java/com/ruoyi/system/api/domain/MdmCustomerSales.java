package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户销售组织视图
 *
 * @TableName mdm_customer_sales
 */
@ApiModel(value = "MdmCustomerSales", description = "客户销售组织视图")
@TableName(value = "mdm_customer_sales")
@Data
public class MdmCustomerSales extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;
    /**
     * 销售组织
     */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    private String vtweg;
    /**
     * 产品组
     */
    @ApiModelProperty(value = "产品组")
    private String spart;
    /**
     * 定价过程分配到该客户
     */
    @ApiModelProperty(value = "定价过程分配到该客户")
    private String kalks;
    /**
     * 客户组
     */
    @ApiModelProperty(value = "客户组")
    private String kdgrp;
    /**
     * 销售地区
     */
    @ApiModelProperty(value = "销售地区")
    private String bzirk;
    /**
     * 价格清单类型
     */
    @ApiModelProperty(value = "价格清单类型")
    private String pltyp;
    /**
     * 该项目的订单可能性
     */
    @ApiModelProperty(value = "该项目的订单可能性")
    private String awahr;
    /**
     * 国际贸易条款;(部分1)
     */
    @ApiModelProperty(value = "国际贸易条款", notes = "(部分1)")
    private String inco1;
    /**
     * 国际贸易条件(部分2)
     */
    @ApiModelProperty(value = "国际贸易条件(部分2)")
    private String inco2;
    /**
     * 每个项目允许的部分交货最大数
     */
    @ApiModelProperty(value = "每个项目允许的部分交货最大数")
    private Integer antlf;
    /**
     * 订单组合标识（0:否;1:是）
     */
    @ApiModelProperty(value = "订单组合标识", notes = "（0:否1:是）")
    private Integer kzazu;
    /**
     * 交货优先级
     */
    @ApiModelProperty(value = "交货优先级")
    private String lprio;
    /**
     * 装运条件
     */
    @ApiModelProperty(value = "装运条件")
    private String vsbed;
    /**
     * 成本估计值限制（未激活）
     */
    @ApiModelProperty(value = "成本估计值限制（未激活）")
    private BigDecimal kvawt;
    /**
     * 货币
     */
    @ApiModelProperty(value = "货币")
    private String waers;
    /**
     * 客户分类(;ABC 分析)
     */
    @ApiModelProperty(value = "客户分类(", notes = "ABC 分析)")
    private String klabc;
    /**
     * 客户的科目分配组
     */
    @ApiModelProperty(value = "客户的科目分配组")
    private String ktgrd;
    /**
     * 付款条件代码
     */
    @ApiModelProperty(value = "付款条件代码")
    private String zterm;
    /**
     * 交货工厂;(自有或外部)
     */
    @ApiModelProperty(value = "交货工厂", notes = "(自有或外部)")
    private String vwerk;
    /**
     * 销售组
     */
    @ApiModelProperty(value = "销售组")
    private String vkgrp;
    /**
     * 销售办事处
     */
    @ApiModelProperty(value = "销售办事处")
    private String vkbur;
    /**
     * 客户组;3
     */
    @ApiModelProperty(value = "客户组", notes = "3")
    private String kvgr3;
    /**
     * 定价标识相关
     */
    @ApiModelProperty(value = "定价标识相关")
    private String prfre;
    /**
     * 客户的销售冻结(销售范围)0:正常;1:冻结
     */
    @ApiModelProperty(value = "客户的销售冻结(销售范围)", notes = "0:正常1:冻结")
    private Integer cassd;

    @ApiModelProperty(value = "客户订单冻结(销售范围)")
    private String aufsd;
    
    /**
     * 过量交货限度
     */
    @ApiModelProperty(value = "过量交货限度")
    private BigDecimal uebto;
    /**
     * 交货不足限度
     */
    @ApiModelProperty(value = "交货不足限度")
    private BigDecimal untto;
    /**
     * 合同帐期KEY
     */
    @ApiModelProperty(value = "合同帐期KEY")
    private String zztest1;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest2;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest3;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest4;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest5;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest6;
    /**
     * 长度为;40 的字符型字段
     */
    @ApiModelProperty(value = "长度为", notes = "40 的字符型字段")
    private String zztest7;
    /**
     * 赊销数据BADI
     */
    @ApiModelProperty(value = "赊销数据BADI")
    private String zztest8;
    /**
     * 订单渠道-价格组(客户)
     */
    @ApiModelProperty(value = "订单渠道-价格组(客户)")
    private String konda;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
