package com.ruoyi.system.api.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 客户主数据基本信息
 */
@ApiModel(value = "客户主数据基本信息")
@Data
public class MdmCustomerBasicVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;
    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称1")
    private String name1;

    @ApiModelProperty(value = "客户名称2")
    private String name2;
    /**
     * 客户账户组
     */
    @ApiModelProperty(value = "客户账户组")
    private String ktokd;
    /**
     * 账户组名称
     */
    @ApiModelProperty(value = "账户组名称")
    private String txt30;
    /**
     * 供应商编码
     */
    @ApiModelProperty(value = "供应商编码")
    private String lifnr;
    /**
     * 国家代码
     */
    @ApiModelProperty(value = "国家代码")
    private String land1;
    /**
     * 国家描述
     */
    @ApiModelProperty(value = "国家描述")
    private String landx;
    /**
     * 地区
     */
    @ApiModelProperty(value = "地区")
    private String ort01;
    /**
     * 邮政编码
     */
    @ApiModelProperty(value = "邮政编码")
    private String pstlz;
    /**
     * 地区（省/自治区/直辖市、市、县）
     */
    @ApiModelProperty(value = "地区（省/自治区/直辖市、市、县）")
    private String regio;
    /**
     * 地区描述
     */
    @ApiModelProperty(value = "地区描述")
    private String bezei;
    /**
     * 排序字段
     */
    @ApiModelProperty(value = "排序字段")
    private String sortl;
    /**
     * 街道和房屋号
     */
    @ApiModelProperty(value = "街道和房屋号")
    private String stras;
    /**
     * 第一个电话号
     */
    @ApiModelProperty(value = "第一个电话号")
    private String telf1;
    /**
     * 地址编码
     */
    @ApiModelProperty(value = "地址编码")
    private String adrnr;
    /**
     * 组代码-PORTAL为集团
     */
    @ApiModelProperty(value = "组代码-PORTAL为集团")
    private String konzs;
    /**
     * 客户分类
     */
    @ApiModelProperty(value = "客户分类")
    private String kukla;
    /**
     * 贸易伙伴的公司标识
     */
    @ApiModelProperty(value = "贸易伙伴的公司标识")
    private String vbund;
    /**
     * 增值税登记号
     */
    @ApiModelProperty(value = "增值税登记号")
    private String stceg;
    /**
     * 主记录的集中删除标志(0:正常;1:删除)
     */
    @ApiModelProperty(value = "主记录的集中删除标志", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer loevm;
    /**
     * 中心记帐冻结(0:正常;1:删除)
     */
    @ApiModelProperty(value = "中心记帐冻结", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer sperr;
    /**
     * 主记录的中心删除冻结(0:正常;1:删除)
     */
    @ApiModelProperty(value = "主记录的中心删除冻结", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer nodel;

    /**
     * 客户公司视图
     */
    private List<MdmCustomerCompanyVO> companies;
    /**
     * 客户销售视图
     */
    private List<MdmCustomerSalesVO> sales;
    /**
     * 客户银行视图
     */
    private List<MdmCustomerBankVO> banks;
    /**
     * 客户信贷区域
     */
    private List<MdmCustomerAreaVO> creditInformation;
    /**
     * 客户合作伙伴信息
     */
    private List<MdmCustomerPartnerVO> partners;

    /**
     * 客户主子关系
     */
    private List<MdmCustomerRelationshipVO> relationship;

    /**
     * 客户管理属性
     */
    private List<MdmCustomerMgtAttributeVO> managementAttributes;

}
