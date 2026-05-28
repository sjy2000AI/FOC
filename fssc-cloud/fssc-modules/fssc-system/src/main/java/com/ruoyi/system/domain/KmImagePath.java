package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 影像地址信息
 * @TableName km_image_path
 */
@TableName(value ="km_image_path")
@Data
public class KmImagePath implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    private String businessId;

    /**
     * 影像地址
     */
    private String imagePath;

    /**
     * 扫描时间
     */
    private Date scanAt;

    /**
     * 删除标记
     */
    private Integer deleteFlag;

    /**
     * 删除时间
     */
    private Date deleteAt;

    /**
     * 删除人账号
     */
    private String deleteBy;

    /**
     * 删除人姓名
     */
    private String deleteByTxt;

    /**
     * 退回原件申请
     */
    private Integer sendBack;

    /**
     * 系统来源
     */
    private String dataSource;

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