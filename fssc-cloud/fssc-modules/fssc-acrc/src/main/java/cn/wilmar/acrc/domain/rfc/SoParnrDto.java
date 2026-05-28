package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单合作伙伴
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoParnrDto implements Serializable {

    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 销售和分销凭证的项目号，不存在不同行项目送到不同地址，则默认传 000000
     */
    @Alias("ITM_NUMBER")
    private String itmNumber;
    /**
     * 合作伙伴功能，WE代表送达方；ZW代表送货地址；AG为买方，借贷项：AG和WE都传
     */
    @Alias("PARTN_ROLE")
    private String partnRole;
    /**
     * 国家，不需要传值
     */
    @Alias("COUNTRY")
    private String country;
    /**
     * 客户编号。AG对应：客户编码；WE：送达方
     */
    @Alias("PARTN_NUMB")
    private String partnNumb;
    /**
     * 住宅号及街道，不需要传值
     */
    @Alias("STREET")
    private String street;
    /**
     * 区域，不需要传值
     */
    @Alias("DISTRICT")
    private String district;
    /**
     * 城市，不需要传值
     */
    @Alias("CITY")
    private String city;
    /**
     * region，不需要传值
     */
    @Alias("REGION")
    private String region;
    /**
     * 名称1，不需要传值
     */
    @Alias("NAME")
    private String name;
    /**
     * 名称2，不需要传值
     */
    @Alias("NAME_2")
    private String name2;
    /**
     * MDP地址ID，不需要传值
     */
    @Alias("ZADDR_ID")
    private String zaddrId;
    /**
     * 城市（与邮政城市不同），不需要传值
     */
    @Alias("HOME_CITY")
    private String homeCity;
    /**
     * MDP地址编码，不需要传值
     */
    @Alias("ZADDR_CODE")
    private String zaddrCode;
}