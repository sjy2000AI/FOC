package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CfgDiscountFeeMappingDTO
 * @Description: 费用映射表上传模版
 * @Author: yangmingrui
 * @CreateAt: 2025-08-14 21:38
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-14 21:38
 * @Comments: 费用映射表上传模版
 * @version: V1.0
 */
@Data
public class CfgDiscountFeeMappingDTO extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING, prompt = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "系统")
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING, prompt = "系统")
    private String kdgrp;

    @ApiModelProperty(value = "扣款方式")
    @Excel(name = "扣款方式", cellType = Excel.ColumnType.STRING, prompt = "扣款方式")
    private String deductionMethod;

    @ApiModelProperty(value = "厂编")
    @Excel(name = "厂编", cellType = Excel.ColumnType.STRING, prompt = "厂编")
    private String cscode;

    @ApiModelProperty(value = "账单扣费名称")
    @Excel(name = "账单扣费名称", cellType = Excel.ColumnType.STRING, prompt = "账单扣费名称")
    private String expenseName;

    @ApiModelProperty(value = "合同条款内容即合同费用名称")
    @Excel(name = "合同条款内容", cellType = Excel.ColumnType.STRING, prompt = "合同条款内容")
    private String contractTermsType;

    @ApiModelProperty(value = "费用投入小类")
    @Excel(name = "费用投入小类", cellType = Excel.ColumnType.STRING, prompt = "费用投入小类")
    private String investSubCategory;

}
