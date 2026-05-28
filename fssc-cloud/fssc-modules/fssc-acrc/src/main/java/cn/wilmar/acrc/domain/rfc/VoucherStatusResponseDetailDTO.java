package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: VoucherStatusResponseDetailDTO
 * @Description: 凭证状态返回结果明细DTO
 * @Author: yangmingrui
 * @CreateAt: 2026-01-08 21:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-01-08 21:08
 * @Comments: 凭证状态返回结果明细DTO
 * @version: V1.0
 */
@ApiModel("凭证状态返回结果明细")
@Data
public class VoucherStatusResponseDetailDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("公司代码")
    @Alias("BUKRS")
    private String bukrs;

    @ApiModelProperty("供应商或客户的帐号")
    @Alias("LIFNR")
    private String lifnr;

    @ApiModelProperty("供应商或客户描述")
    @Alias("LITXT")
    private String liTxt;

    @ApiModelProperty("特殊总帐标识")
    @Alias("UMSKZ")
    private String umskz;

    @ApiModelProperty("会计凭证编号")
    @Alias("BELNR")
    private String belnr;

    @ApiModelProperty("会计凭证中的行项目数")
    @Alias("BUZEI")
    private String buzei;

    @ApiModelProperty("会计年度")
    @Alias("GJAHR")
    private String gjahr;

    @ApiModelProperty("凭证中的过帐日期")
    @Alias("BUDAT")
    private String budat;

    @ApiModelProperty("凭证中的凭证日期")
    @Alias("BLDAT")
    private String bldat;

    @ApiModelProperty("凭证类型")
    @Alias("BLART")
    private String blart;

    @ApiModelProperty("货币码")
    @Alias("WAERS")
    private String waers;

    @ApiModelProperty("记帐代码")
    @Alias("BSCHL")
    private String bschl;

    @ApiModelProperty("借方/贷方标识")
    @Alias("SHKZG")
    private String shkzg;

    @ApiModelProperty("总账科目")
    @Alias("HKONT")
    private String hkont;

    @ApiModelProperty("凭证货币金额")
    @Alias("WRBTR")
    private String wrbtr;

    @ApiModelProperty("销售/购买税代码")
    @Alias("MWSKZ")
    private String mwskz;

    @ApiModelProperty("项目文本")
    @Alias("SGTXT")
    private String sgTxt;

    @ApiModelProperty("分配编号")
    @Alias("ZUONR")
    private String zuonr;

    @ApiModelProperty("参考凭证编号")
    @Alias("XBLNR")
    private String xblnr;

    @ApiModelProperty("外部合同号")
    @Alias("XREF3")
    private String xref3;

    @ApiModelProperty("采购凭证号")
    @Alias("EBELN")
    private String ebeln;

    @ApiModelProperty("采购凭证的项目编号")
    @Alias("EBELP")
    private String ebelp;

    @ApiModelProperty("订单号")
    @Alias("AUFNR")
    private String aufnr;

    @ApiModelProperty("工作分解结构元素 (WBS 元素)")
    @Alias("PROJK")
    private String projk;

    @ApiModelProperty("用于到期日计算的基准日期")
    @Alias("ZFBDT")
    private String zfbdt;

    @ApiModelProperty("付款条件代码")
    @Alias("ZTERM")
    private String zterm;

    @ApiModelProperty("付款方式")
    @Alias("ZLSCH")
    private String zlsch;

    @ApiModelProperty("收付冻结码")
    @Alias("ZLSPR")
    private String zlspr;

    @ApiModelProperty("业务线")
    @Alias("XREF1")
    private String xref1;

    @ApiModelProperty("原始凭证号")
    @Alias("REBZG")
    private String rebzg;

    @ApiModelProperty("原始凭证年度")
    @Alias("REBZJ")
    private String rebzj;

    @ApiModelProperty("原始凭证行项目")
    @Alias("REBZZ")
    private String rebzz;

    @ApiModelProperty("原始凭证金额")
    @Alias("REWRBTR")
    private String rewrbtr;

    @ApiModelProperty("下列凭证类型")
    @Alias("REBZT")
    private String rebzt;

    @ApiModelProperty("信用控制范围")
    @Alias("KKBER")
    private String kkber;
    
}
