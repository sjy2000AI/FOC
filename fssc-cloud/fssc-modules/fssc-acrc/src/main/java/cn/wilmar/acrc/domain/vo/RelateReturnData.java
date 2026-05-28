package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: RelateReturnData
 * @Description: 关联返还数据
 * @Author: yangmingrui
 * @CreateAt: 2025-08-26 20:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-26 20:56
 * @Comments: 关联返还数据
 * @version: V1.0
 */
@Data
@ApiModel("关联返还数据")
public class RelateReturnData implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "行项目序号")
    private String strItemNum;

    @ApiModelProperty(value = "数据类别")
    private String dataType;

    @ApiModelProperty(value = "实扣金额")
    private java.math.BigDecimal buckleAmount;

    @ApiModelProperty(value = "流程类型")
    private String reProcType;

    @ApiModelProperty(value = "流程类型描述")
    private String reProcTypeTxt;

    @ApiModelProperty(value = "关联业务单号", notes = "票折流程单号")
    private String relationBusId;

    @ApiModelProperty(value = "关联行项目序号", notes = "序号")
    private String relationItemNum;

    @ApiModelProperty(value = "关联行项目Id")
    private String relationItemId;

    @ApiModelProperty(value = "关联数据类别")
    private String reDataType;

    @ApiModelProperty(value = "处理方式")
    private String refundType;

    @ApiModelProperty(value = "结算单号")
    private String docNo;

    @ApiModelProperty(value = "费用单号")
    private String expenseNo;

    @ApiModelProperty(value = "费用名称")
    private String expenseName;

    @ApiModelProperty(value = "关联实扣金额", notes = "扣费金额（含税）")
    private java.math.BigDecimal reBuckleAmount;

    @ApiModelProperty(value = "关联实扣金额(不含税)", notes = "扣费金额（不含税）")
    private java.math.BigDecimal reBuckleAmountNoTax;

    @ApiModelProperty(value = "关联拆分金额")
    private java.math.BigDecimal reSplitAmount;

    @ApiModelProperty(value = "拆分金额")
    private java.math.BigDecimal splitAmount;

    @ApiModelProperty(value = "已返还金额")
    private java.math.BigDecimal paidAmount;

    @ApiModelProperty(value = "本次返还金额")
    private java.math.BigDecimal currAmount;

    @ApiModelProperty(value = "待关联金额")
    private BigDecimal avaliableAmount;

    @ApiModelProperty(value = "已关联金额")
    private BigDecimal usedAmount;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "关联对账批次号")
    private String reBatchNo;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "事业部描述")
    private String buTxt;

    @ApiModelProperty(value = "被关联行的已解决金额")
    private BigDecimal resolvedAmt;

    private String fromSource;
}
