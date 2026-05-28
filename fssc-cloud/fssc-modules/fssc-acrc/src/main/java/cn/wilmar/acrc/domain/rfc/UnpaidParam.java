package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: UnpaidParam
 * @description: 封装查询赊销清账未清项&发票清账状态
 * @author: guofeng5
 * @createAt: 2024-03-20 9:38
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-20 9:38
 * @comments: ZRFC_AR_GET_UNPAID_MULE2SAP
 * @version: V1.0
 */
@Data
public class UnpaidParam {
    @ApiParam(value = "公司代码")
    @Alias("IM_BUKRS")
    private String imBukrs;
    @ApiParam(value = "销售组织")
    @Alias("IM_VKORG")
    private String imVkorg;
    @ApiParam(value = "组代码/集团")
    @Alias("IM_KONZS")
    private String imKonzs;
    @ApiParam(value = "客户组/所属系统")
    @Alias("IM_KDGRP")
    private String imKdgrp;
    @ApiParam(value = "客户编号")
    @Alias("IM_KUNNR")
    private String imKunnr;
    @ApiParam(value = "信贷范围")
    @Alias("IM_KKBER")
    private String imKkber;
    @ApiParam(value = "是否查询结算单关系，非空表示是")
    @Alias("IM_JSD")
    private String imJsd;
    @ApiParam(value = "全电VAT号码")
    @Alias("IT_VATNUM")
    private List<UnpaidParamVatNum> itVatnum;
    @ApiParam(value = "开票凭证")
    @Alias("IT_MAIN")
    private List<UnpaidParamVbeln> itMain;
}