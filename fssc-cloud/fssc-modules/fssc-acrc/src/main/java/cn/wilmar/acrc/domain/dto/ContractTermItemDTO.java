package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ContractTermItemDTO
 * @Description: 合同条款计提/调整/冲销行项目
 * @Author: yangmingrui
 * @CreateAt: 2025-10-28 9:36
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-10-28 9:36
 * @Comments: 合同条款计提/调整/冲销行项目
 * @version: V1.0
 */
@Data
@ApiModel("合同条款计提/调整/冲销行项目")
public class ContractTermItemDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务编号")
    private String businessId;

    @ApiModelProperty(value = "行项目编号")
    private String itemId;

    @ApiModelProperty(value = "会计年度变式")
    private String fiYearVar;

    @ApiModelProperty(value = "会计年度")
    private BigDecimal fiYear;

    @ApiModelProperty(value = "费用期间")
    private String periodCost;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "客户编码")
    private String kunnr;

    @ApiModelProperty(value = "客户名称")
    private String kuntx;

    @ApiModelProperty(value = "成本中心")
    private String kostl;

    @ApiModelProperty(value = "物料大类")
    private String matnrType;

    @ApiModelProperty(value = "物料中类")
    private String matnrSubtype;

    @ApiModelProperty(value = "物料中类描述")
    private String matnrSubtypeDesc;

    @ApiModelProperty(value = "物料小类")
    private String matnrSmallType;

    @ApiModelProperty(value = "品牌")
    private String brand;

    @ApiModelProperty(value = "返利类型")
    private String rebateType;

    @ApiModelProperty(value = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty(value = "合同条款内容")
    private String contractTermsType;

    @ApiModelProperty(value = "合同约定条款")
    private String contractTermsTxt;

    @ApiModelProperty(value = "是否含税扣除")
    private String taxInclusive;

    @ApiModelProperty(value = "计算基础是否含税")
    private String countBasisTax;

    @ApiModelProperty(value = "数据来源")
    private String dataSource;

    @ApiModelProperty(value = "百分比/单位金额")
    private String amountUnits;

    @ApiModelProperty(value = "固定金额")
    private BigDecimal fixedAmount;

    @ApiModelProperty(value = "费用类型")
    private String costType;

    @ApiModelProperty(value = "费用投入小类")
    private String costSubtype;

    @ApiModelProperty(value = "产线")
    private String yline;

    @ApiModelProperty(value = "计提/调整/冲销金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "计提/调整/冲销凭证")
    private String voucher;

    @ApiModelProperty(value = "生成记账凭证是否成功")
    private String typ;

    @ApiModelProperty(value = "生成记账凭证返回消息")
    private String message;

    @ApiModelProperty(value = "凭证标识号")
    private String voucherIndex;

    @ApiModelProperty(value = "费用类型描述")
    private String costTypeTxt;

    @ApiModelProperty(value = "内部审批单号")
    private String orderid;

    @ApiModelProperty(value = "物料大类描述")
    private String datxt;

    @ApiModelProperty(value = "成本中心描述")
    private String ltext;

    @ApiModelProperty(value = "信贷范围描述")
    private String kkberTxt;

    @ApiModelProperty(value = "数据来源描述")
    private String dataSourceTxt;

    @ApiModelProperty(value = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty(value = "计提比例")
    private BigDecimal accruePercent;

}
