package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 价差尾差配置表
 * @Author: xinpu
 * @Date: 2024-05-16 9:10
 * @Version: v1.0
 **/
@ApiModel(value = "CfgSpreadTail", description = "价差尾差配置表")
@TableName(value ="cfg_spread_tail")
@Data
public class CfgSpreadTail extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 事业部
     */
    private String bu;
    /**
     * 客户组3
     */
    private String kvgr3;
    /**
     * 客户小类
     */
    private String zkhxldm;
    /**
     * 物料中类
     */
    private String mrtlClassCode;
    /**
     * 贸易类型：0-正常厂编；1-非贸易厂编
     */
    private String mydd;
    /**
     * 单位：箱，吨，最小包装单位，与对账规则一样
     */
    private String unit;
    /**
     * 金额
     */
    private BigDecimal amount;
    /**
     * 动态权重
     */
    @TableField(exist = false)
    private int weight;
}