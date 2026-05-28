package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: CreateCcostInputDetail
 * @Description: 合同条款冲销接口入参
 * @Author: yangmingrui
 * @CreateAt: 2025-08-20 13:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-20 13:19
 * @Comments: 合同条款冲销接口入参
 * @version: V1.0
 */
@Data
@ApiModel("合同条款冲销接口请求参数明细")
public class CreateCcostInputDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("公司代码")
    @Alias("BUKRS")
    private String bukrs;

    @ApiModelProperty("销售组织")
    @Alias("VKORG")
    private String vkorg;

    @ApiModelProperty("申请单号")
    @Alias("NUM")
    private String num;

    @ApiModelProperty("凭证标识号")
    @Alias("SID")
    private String sid;

    @ApiModelProperty("操作类型")
    @Alias("ACTION")
    private String action;

    @ApiModelProperty("记账日期")
    @Alias("BUDAT")
    private String budat;

    @ApiModelProperty("审批单年份")
    @Alias("GJAHR")
    private String gjahr;

    @ApiModelProperty("费用期间")
    @Alias("MONAT")
    private String monat;

    @ApiModelProperty("信贷范围")
    @Alias("KKBER")
    private String kkber;

    @ApiModelProperty("客户")
    @Alias("KUNNR")
    private String kunnr;

    @ApiModelProperty("成本中心")
    @Alias("KOSTL")
    private String kostl;

    @ApiModelProperty("物料大类")
    @Alias("DALEI")
    private String dalei;

    @ApiModelProperty("物料中类")
    @Alias("XILEI")
    private String xilei;

    @ApiModelProperty("中类描述")
    @Alias("XICHT")
    private String xicht;

    @ApiModelProperty("合同条款内容")
    @Alias("ZUONR")
    private String zuonr;

    @ApiModelProperty("费用类型编码")
    @Alias("CTYPE")
    private String ctype;

    @ApiModelProperty("费用类型描述")
    @Alias("CTYPETXT")
    private String ctypeTxt;

    @ApiModelProperty("费用投入小类")
    @Alias("XXTXT")
    private String xxtxt;

    @ApiModelProperty("产线")
    @Alias("VTEXT")
    private String vtext;

    @ApiModelProperty("金额")
    @Alias("WRBTR")
    private String wrbtr;
}
