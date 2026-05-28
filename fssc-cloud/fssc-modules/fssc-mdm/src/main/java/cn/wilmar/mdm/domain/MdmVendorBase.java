package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "供应商基础信息")
@TableName(value = "mdm_vendor_base")
@Data
public class MdmVendorBase extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 供应商代码
     */
    private String vendorCode;

    /**
     * 供应商名称（供应商公司名称），SAP会拼接
     */
    private String vendorName;

    /**
     * 供应商名称1
     */
    private String vendorNameLine1;

    /**
     * 供应商名称2
     */
    private String vendorNameLine2;

    /**
     * 供应商名称3
     */
    private String vendorNameLine3;

    /**
     * 供应商名称4
     */
    private String vendorNameLine4;

    /**
     * 账户组
     */
    private String accountGroup;

    /**
     * 账户组名称
     */
    private String accountGroupName;

    /**
     * 供应商电话
     */
    private String telephone;

    /**
     * 供应商传真
     */
    private String faxNumber;

    /**
     * 地区
     */
    private String region;

    /**
     * 地区描述
     */
    private String regionDescription;

    /**
     * 街道
     */
    private String streetAddress;

    /**
     * 客户编号
     */
    private String customerNumber;

    /**
     * 创建日期
     */
    private String createdDate;

    /**
     * 国家
     */
    private String country;

    /**
     * 国家描述
     */
    private String countryDescription;

    /**
     * 创建对象的人员名称
     */
    private String createdBy;

    /**
     * 搜索项1
     */
    private String searchTerm;

    /**
     * 邮政编码
     */
    private String postalCode;

    /**
     * 邮编城市
     */
    private String cityByPostalCode;

    /**
     * 集中删除标志    删除标记，供应商没有不再发生业务
     */
    private String deletionFlag;

    /**
     * 增值税号码    供应商税号（供应商公司税号）
     */
    private String vatNumber;

    /**
     * 中心记帐冻结
     */
    private String accountingBlocked;

    /**
     * 中心采购冻结
     */
    private String purchasingBlocked;

    /**
     * 贸易伙伴
     */
    private String tradingPartner;

    /**
     * 组代码
     */
    private String groupCode;

    /**
     * 是否上关联方对账平台 X-上关联方
     */
    private String relatedPartyPlatformFlag;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    private Integer delFlag;

    /**
     * IDOC序列号
     */
    private String serial;
}
