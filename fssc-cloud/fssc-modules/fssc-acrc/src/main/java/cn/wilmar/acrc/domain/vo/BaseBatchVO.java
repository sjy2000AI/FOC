package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: GenBatchVo
 * @Description: 待生成对账批次数据VO
 * @Author: yangmingrui
 * @CreateAt: 2024-01-11 14:42
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-11 14:42
 * @Comments: 待生成对账批次数据VO
 * @version: V1.0
 */
@Data
@ApiModel("待生成对账批次数据")
public class BaseBatchVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("对账批次号")
    private String batchNo;

    @ApiModelProperty("销售组织代码")
    private String salesOrg;

    @ApiModelProperty("客户代码")
    private String cust;

    @ApiModelProperty("事业部代码")
    private String bu;

    @ApiModelProperty("是否提交金税开票")
    private int isSubmit;

    @ApiModelProperty("对账日期")
    private Date batchDate;

    @ApiModelProperty("是否已开金税")
    private int isInvoice;

    @ApiModelProperty("是否判断PGI日期")
    private int judgePgiDate;

    @ApiModelProperty("排除拆分数据")
    private boolean excludeSplit;

    @ApiModelProperty("公司代码")
    private String bukrs;

    @ApiModelProperty(value = "是否排除SAP金额为0的数据", notes = "对账数据排除有系统发票号且金额=0的数据（即系统发票号有值且KZWI1=0）")
    private boolean excludeSapZeroAmt;

    @ApiModelProperty("业务单号")
    private String businessId;

    private boolean isNeg;

    @ApiModelProperty(value = "是否允许直接开票Y是N否")
    private String isAllowDirectInvoice;

}
