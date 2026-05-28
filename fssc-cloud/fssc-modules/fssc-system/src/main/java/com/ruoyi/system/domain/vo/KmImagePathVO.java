package com.ruoyi.system.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: KmImagePathVO
 * @Description: 影像信息VO类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-25 11:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-25 11:01
 * @Comments: 影像信息VO类
 * @version: V1.0
 */
@ApiModel(value = "影像信息", description = "影像信息")
@Data
public class KmImagePathVO extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id", notes = "id")
    @Alias("id")
    @JsonProperty("id")
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    @Alias("businessId")
    @JsonProperty("businessId")
    private String businessId;

    /**
     * 影像地址
     */
    @ApiModelProperty(value = "影像地址", notes = "影像地址")
    @Alias("imagePath")
    @JsonProperty("imagePath")
    private String imagePath;

    /**
     * 扫描时间
     */
    @ApiModelProperty(value = "扫描时间", notes = "扫描时间")
    @Alias("scanAt")
    @JsonProperty("scanAt")
    private Date scanAt;

    /**
     * 删除标记
     */
    @ApiModelProperty(value = "删除标记", notes = "删除标记")
    @Alias("deleteFlag")
    @JsonProperty("deleteFlag")
    private Integer deleteFlag;

    /**
     * 删除时间
     */
    @ApiModelProperty(value = "删除时间", notes = "删除时间")
    @Alias("deleteAt")
    @JsonProperty("deleteAt")
    private Date deleteAt;

    /**
     * 删除人账号
     */
    @ApiModelProperty(value = "删除人账号", notes = "删除人账号")
    @Alias("deleteBy")
    @JsonProperty("deleteBy")
    private String deleteBy;

    /**
     * 删除人姓名
     */
    @ApiModelProperty(value = "删除人姓名", notes = "删除人姓名")
    @Alias("deleteByTxt")
    @JsonProperty("deleteByTxt")
    private String deleteByTxt;

    /**
     * 退回原件申请
     */
    @ApiModelProperty(value = "退回原件申请", notes = "退回原件申请")
    @Alias("sendBack")
    @JsonProperty("sendBack")
    private Integer sendBack;

    /**
     * 系统来源
     */
    @ApiModelProperty(value = "系统来源", notes = "系统来源")
    @Alias("dataSource")
    @JsonProperty("dataSource")
    private String dataSource;
}
