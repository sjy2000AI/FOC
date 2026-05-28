package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 人工开票-红旗配置表
 */
@Data
@ApiModel(description = "人工开票-红旗配置表")
@TableName("acrc_manual_invoice_hongqi_config")
public class AcrcManualInvoiceHongqiConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 类型（1-粮油,2-非粮油）
     */
    @ApiModelProperty(value = "类型（1-粮油,2-非粮油）")
    @TableField("type")
    private String type;

    /**
     * 物料中类
     */
    @ApiModelProperty(value = "物料中类")
    @TableField("mid_class")
    private String midClass;

    @ApiModelProperty(value = "物料中类列表")
    @TableField(exist = false)
    private List<String> midClassList;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @TableField("create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField("update_time")
    private Date updateTime;
}
