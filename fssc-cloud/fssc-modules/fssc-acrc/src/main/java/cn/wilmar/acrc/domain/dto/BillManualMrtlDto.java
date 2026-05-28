package cn.wilmar.acrc.domain.dto;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
/**
 * @Description: 票折批次内可用物料类
 * @Author: xinpu
 * @Date: 2025-02-19 18:18
 * @Version: v1.0
 **/
@Data
public class BillManualMrtlDto extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "物料")
    private String mrtl;

    @ApiModelProperty(value = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "税率")
    private BigDecimal tax;

    @ApiModelProperty(value = "折后金额（含税）")
    private BigDecimal priceAftDisc;

    @ApiModelProperty(value = "分销渠道")
    private String saleChannel;

    @ApiModelProperty(value = "分销渠道名称")
    private String saleChannelTxt;

    // 物料自动分摊合计金额 - 票折数据用 xinpu20250217
    @ApiModelProperty(value = "合计折后金额（含税），新增和修改忽略")
    @TableField(value = "sum(price_aft_disc)", updateStrategy = FieldStrategy.IGNORED, insertStrategy = FieldStrategy.IGNORED)
    private BigDecimal sumPriceAftDisc;
}
