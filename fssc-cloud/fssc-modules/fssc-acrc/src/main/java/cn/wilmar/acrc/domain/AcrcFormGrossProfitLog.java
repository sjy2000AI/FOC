package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 营销毛利占用记录表
 *
 * @TableName acrc_form_gross_profit_log
 */
@TableName(value = "acrc_form_gross_profit_log")
@Data
public class AcrcFormGrossProfitLog extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 对账批次号
     */
    private String batchNo;
    /**
     * 公司代码
     */
    private String companyCode;
    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 产品组编码
     */
    private String productGroup;
    /**
     * 产品组描述
     */
    private String productGroupTxt;
    /**
     * 归属项目组编码
     */
    private String projectTeam;
    /**
     * 归属项目组描述
     */
    private String projectTeamTxt;
    /**
     * 占用金额
     */
    private BigDecimal usedAmount;
    /**
     * 状态(1-删除；0-正常)
     */
    private Integer status;
    /**
     * 单据号
     */
    private String businessId;
}
