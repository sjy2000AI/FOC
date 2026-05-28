package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 票折记账明细信息
 * @TableName diff_form_account_item
 */
@ApiModel("票折记账明细信息")
@TableName(value ="diff_form_account_item")
@Data
public class DiffFormAccountItem extends BaseEntity {

    @ApiModelProperty("id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("行项目序号")
    @Excel(name = "序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("产线")
    @Excel(name = "产线")
    private String prodLine;

    @ApiModelProperty("产线名称")
    private String prodLineTxt;

    @ApiModelProperty("物料大类编号")
    private String dalei;

    @ApiModelProperty("物料大类描述")
    @Excel(name = "物料大类")
    private String datxt;

    @ApiModelProperty("物料中类编号")
    private String xilei;

    @ApiModelProperty("物料中类描述")
    @Excel(name = "物料中类")
    private String xicht;

    @ApiModelProperty("物料小小类编号")
    private String xxlei2;

    @ApiModelProperty("物料小小类描述")
    @Excel(name = "物料小小类")
    private String xxtxt2;

    @ApiModelProperty("品牌")
    @Excel(name = "品牌")
    private String pinpa;

    @ApiModelProperty("冲销金额")
    @Excel(name = "冲销金额")
    private BigDecimal cxAmount;

    @ApiModelProperty("推送SAP标识，0-未推送，1-已推送")
    private Integer sendSapFlag;

    @ApiModelProperty("推送SAP的唯一标识")
    private String sapIntId;

    @ApiModelProperty("合同条款冲销凭证")
    @Excel(name = "凭证号")
    private String cxVoucher;

    @ApiModelProperty("合同条款冲销结果")
    private String cxType;

    @ApiModelProperty("合同条款冲销SAP消息")
    @Excel(name = "接口返回消息")
    private String cxMessage;

    @ApiModelProperty("合同条款编号")
    private String contractTermsId;

    @ApiModelProperty("合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty("内部审批单号")
    private String orderId;

    @ApiModelProperty("成本中心")
    private String costCenter;

    @ApiModelProperty("合同费用名称")
    @Excel(name = "合同费用名称")
    private String contractTermsType;

    @ApiModelProperty(value = "费用类型代码", notes = "01-返利费用;02-直销费用;03-营销费用")
    private String costCategory;

    @ApiModelProperty(value = "费用类型描述", notes = "01-返利费用;02-直销费用;03-营销费用")
    @TableField(exist = false)
    @Excel(name = "费用类型")
    private String costCategoryTxt;

    @ApiModelProperty("费用投入小类")
    @TableField("cost_subtype")
    private String costSubType;

    @ApiModelProperty(value = "审批单年份")
    private String contractAppYear;

    @ApiModelProperty(value = "费用区间")
    @Excel(name = "费用区间")
    private String periodCost;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "凭证id")
    private Long voucherId;

    @ApiModelProperty(value = "凭证年份")
    private String gjahr;

}