package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 提单交货单合作伙伴ZSGSD004
 * @TableName mdm_sap_delvo_part
 */
@TableName(value ="mdm_sap_delvo_part")
@Data
public class MdmSapDelvoPart implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售和分销凭证号
     */
    private String vbeln;

    /**
     * 合作伙伴功能
     */
    private String parvw;

    /**
     * 合伙人号码(sap)
     */
    private String parid;

    /**
     * 名称1
     */
    private String name1;

    /**
     * 名称2
     */
    private String name2;

    /**
     * 街道
     */
    private String street;

    /**
     * 城市
     */
    private String city1;

    /**
     * 国家/地区代码
     */
    private String country;

    /**
     * 地区（省/自治区/直辖市、市、县
     */
    private String region;

    /**
     * 城市邮政编码
     */
    @JsonProperty("post_code1")
    @Alias("post_code1")
    private String postCode1;

    /**
     * 第一个传真号:拨号 + 编号
     */
    @JsonProperty("fax_number")
    @Alias("fax_number")
    private String faxNumber;

    /**
     * 第一个电话号码：区号+ 号码
     */
    @JsonProperty("tel_number")
    @Alias("tel_number")
    private String telNumber;

    /**
     * 区域
     */
    private String city2;

    /**
     * 描述
     */
    @JsonProperty("region_txt")
    @Alias("region_txt")
    private String regionTxt;

    /**
     * 街道2
     */
    @JsonProperty("str_suppl1")
    @Alias("str_suppl1")
    private String strSuppl1;

    /**
     * 街道3
     */
    @JsonProperty("str_suppl2")
    @Alias("str_suppl2")
    private String strSuppl2;

    /**
     * 名称4
     */
    private String name4;

    /**
     * 城市（与邮政城市不同）
     */
    @JsonProperty("home_city")
    @Alias("home_city")
    private String homeCity;

    /**
     * 业务合作伙伴的客户描述(工厂，存储地点 )
     */
    private String knref;

    /**
     * 标识：删除输入 1:是 0:否
     */
    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer delflg=0;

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