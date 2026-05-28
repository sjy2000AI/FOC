package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 客户管理属性
 */
@TableName(value = "mdm_customer_mgt_attr")
@Data
public class MdmCustomerMgtAttr extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 客户编码
     */
    private String kunnr;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 分销渠道
     */
    private String vtweg;

    /**
     * 业务线
     */
    private String zywx;

    /**
     * 油化客户类型代码
     */
    private String zyklx;

    /**
     * 客户系统代码
     */
    private String zkxtdm;

    /**
     * 唯一营业所标记
     */
    private String zsfysbz;

    /**
     * 餐饮营业所/渠道
     */
    private String zcyqud;

    /**
     * 渠道线
     */
    private String zqdx;

    /**
     * 营业所代码
     */
    private String zyysdm;

    /**
     * 经销商定位
     */
    private String zjxsdw;

    /**
     * 经销商分级分类
     */
    private String zjxsfjfl;

    /**
     * 客户小类
     */
    private String zkhxldm;

    /**
     * 客户大类
     */
    private String zkhdldm;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
