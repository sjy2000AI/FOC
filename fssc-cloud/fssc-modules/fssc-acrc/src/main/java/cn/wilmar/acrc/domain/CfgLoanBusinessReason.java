package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description: 借贷项业务原因订单原因配置表
 * @Author: xinpu
 * @Date: 2024-03-18 10:08
 * @Version: v1.0
 **/
@ApiModel(value = "CfgLoanBusinessReason", description = "借贷项业务原因订单原因配置表")
@TableName(value ="cfg_loan_business_reason")
@Data
public class CfgLoanBusinessReason extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程类型编码
     */
    private String procType;

    /**
     * 流程类型名称
     */
    private String procTypeTxt;

    /**
     * 业务线编码-事业部
     */
    private String yline;

    /**
     * 业务线名称
     */
    private String ylineTxt;

    /**
     * sap订单原因代码
     */
    private String orderType;

    /**
     * sap订单原因名称
     */
    private String orderTypeTxt;

    /**
     * 业务原因代码
     */
    private String busiReason;

    /**
     * 业务原因描述
     */
    private String busiReasonTxt;
}