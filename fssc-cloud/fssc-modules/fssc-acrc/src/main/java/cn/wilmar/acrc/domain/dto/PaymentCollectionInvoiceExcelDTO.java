package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: PaymentCollectionInvoiceExcelDTO
 * @Description: 回款明细获取流程发票信息DTO
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 14:41
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 14:41
 * @Comments: 回款明细获取流程发票信息DTO
 * @version: V1.0
 */
@Data
public class PaymentCollectionInvoiceExcelDTO extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 金税发票号
     */
    @ApiModelProperty(value = "金税发票号")
    @ExcelProperty(value = "金税发票号")
    private String vatNum;

    /**
     * 结算单号
     */
    @ApiModelProperty(value = "结算单号")
    @ExcelProperty(value = "结算单号")
    private String docNo;

    /**
     * 发票金额（含税）
     */
    @ApiModelProperty(value = "发票金额（含税）")
    @ExcelProperty(value = "发票金额（含税）")
    private BigDecimal vatAmount;

    /**
     * 是否部分清账，1是，0否
     */
    @ApiModelProperty(value = "是否部分清账，1是，0否")
    @ExcelProperty(value = "是否部分清账")
    private Integer partStac;

    /**
     * 清账金额
     */
    @ApiModelProperty(value = "清账金额")
    @ExcelProperty(value = "清账金额")
    private BigDecimal clearAmount;

    /**
     * 金税发票
     */
    @ApiModelProperty(value = "金税发票日期")
    @ExcelProperty(value = "金税发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date vatDate;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @ExcelProperty(value = "销售组织")
    private String salesOrg;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    @ExcelProperty(value = "信贷范围")
    private String kkber;

    /**
     * 客户
     */
    @ApiModelProperty(value = "客户")
    @ExcelProperty(value = "客户")
    private String cust;
}
