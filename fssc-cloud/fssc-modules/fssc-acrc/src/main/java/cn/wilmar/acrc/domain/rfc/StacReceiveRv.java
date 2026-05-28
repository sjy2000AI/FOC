package cn.wilmar.acrc.domain.rfc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.JsonDateDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * sap推送过来的rv单信息
 */
@Data
@ApiModel(value = "StacReceiveRv",description = "SAP推送过来的RV单信息")
public class StacReceiveRv {

    @ApiModelProperty(value = "单据号")
    private String businessId;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "客户")
    private String kunnr;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "rv单号码")
    private String xblnr;

    @ApiModelProperty(value = "会计凭证编号")
    private String belnr;

    @ApiModelProperty(value = "会计凭证中的行项目数")
    private String buzei;

    @ApiModelProperty(value = "未清凭证记账日期")
    @JsonDeserialize(using = JsonDateDeserializer.class)
    private Date budat;

    @ApiModelProperty(value = "rv单记账日期")
    @JsonDeserialize(using = JsonDateDeserializer.class)
    private Date jzdat;

    @ApiModelProperty(value = "rv单剩余金额")
    private BigDecimal wrbtrRv;

    @ApiModelProperty(value = "银行流水号")
    private String bankrefid;

    @ApiModelProperty(value = "银行流水金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "货币")
    private String waers;

    @ApiModelProperty(value = "br单号")
    private String accno;

    @ApiModelProperty(value = "项目文本")
    private String sgtxt;

    @ApiModelProperty(value = "申请人ad账号")
    private String uname;
}