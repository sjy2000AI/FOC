package cn.wilmar.acrc.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: PaymentCollectionZkExcelDTO
 * @Description: 回款明细获取流程账扣信息DTO
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 15:17
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 15:17
 * @Comments: 回款明细获取流程账扣信息DTO
 * @version: V1.0
 */
@Data
public class PaymentCollectionZkExcelDTO extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账单扣费名称
     */
    @ApiModelProperty(value = "账单扣费名称")
    @ExcelProperty("账单扣费名称")
    private String deductionName;

    /**
     * 扣费金额（含税）
     */
    @ApiModelProperty(value = "扣费金额（含税）")
    @ExcelProperty("扣费金额（含税）")
    private BigDecimal deductionAmount;

    /**
     * 结算单号
     */
    @ApiModelProperty(value = "结算单号")
    @ExcelProperty("结算单号")
    private String docNo;

    /**
     * 账扣单号
     */
    @ApiModelProperty(value = "账扣单号")
    @ExcelProperty("账扣单号")
    private String deductionNo;

    /**
     * 账扣备注
     */
    @ApiModelProperty(value = "账扣备注")
    @ExcelProperty("账扣备注")
    private String deductionRemark;

    /**
     * 门店
     */
    @ApiModelProperty(value = "门店")
    @ExcelProperty("门店")
    private String storeName;

    /**
     * 扣费区间
     */
    @ApiModelProperty(value = "扣费区间")
    @ExcelProperty("扣费区间")
    private String deductionInterval;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @ExcelProperty("销售组织")
    private String salesOrg;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    @ExcelProperty("信贷范围")
    private String kkber;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户")
    @ExcelProperty("客户")
    private String cust;
}
