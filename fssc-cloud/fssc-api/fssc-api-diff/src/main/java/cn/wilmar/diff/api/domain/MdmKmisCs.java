package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: kmis厂编主数据表
 * @Author: xinpu
 * @Date: 2024-01-24 9:48
 * @Version: v1.0
 */
@ApiModel(value = "MdmKmisCs", description = "kmis厂编主数据表")
@TableName(value = "mdm_kmis_cs")
@Data
public class MdmKmisCs extends BaseEntity implements Serializable {
    /** 序号 */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "序号")
    private Long id;
    /** 销售组织 */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /** 分销渠道 */
    @ApiModelProperty(value = "分销渠道")
    private String vtweg;
    /** 财年 */
    @ApiModelProperty(value = "财年")
    private Integer gjahr;
    /** 产品组 */
    @ApiModelProperty(value = "产品组")
    private String spart;
    /** 售达方 */
    @ApiModelProperty(value = "售达方")
    private String kunnr;
    /** 厂商编码代码 */
    @ApiModelProperty(value = "厂商编码代码")
    private String csid;
    /** 厂商编码 */
    @ApiModelProperty(value = "厂商编码")
    private String cscode;
    /** 厂商编码描述 */
    @ApiModelProperty(value = "厂商编码描述")
    private String cstext;
    /** 类型:01创建、02修改&清零、03禁用 */
    @ApiModelProperty(value = "类型:01创建、02修改&清零、03禁用")
    private String ztype;
    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    private String cname;
    /** 日期 */
    @ApiModelProperty(value = "日期")
    private String cdate;
    /** 时间 */
    @ApiModelProperty(value = "时间")
    private String ctims;
    /** 厂编类型 */
    @ApiModelProperty(value = "厂编类型")
    private String cstype;
    /** 最后修改时间 */
    @ApiModelProperty(value = "最后修改时间")
    private Date changeAt;
    /** k系统单据号 */
    @ApiModelProperty(value = "k系统单据号")
    private String billid;
    /** k系统项目id */
    @ApiModelProperty(value = "k系统项目id")
    private String sno;
    /** 日志序号 */
    @ApiModelProperty(value = "日志序号")
    private Long logId;
}