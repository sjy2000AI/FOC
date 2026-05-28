package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账扣费用-修改会计凭证接口行项目 DTO (ZSAR0061)
 * <p>
 * 对应 RFC: ZRFC_EPM3_DOCUMENT_CHANGE，参数表: IT_IMPORT
 * </p>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeDocumentChangeItemDTO", description = "账扣费用-修改会计凭证行项目 (ZSAR0061)")
@Data
public class StacBillFeeDocumentChangeItemDTO {

    @ApiModelProperty("每笔凭证的唯一ID")
    @JsonProperty("INTID")
    private String intid;

    @ApiModelProperty("公司代码")
    @JsonProperty("BUKRS")
    private String bukrs;

    @ApiModelProperty("会计凭证号码")
    @JsonProperty("BELNR")
    private String belnr;

    @ApiModelProperty("财年")
    @JsonProperty("GJAHR")
    private String gjahr;

    @ApiModelProperty("会计凭证中的行项目数")
    @JsonProperty("BUZEI")
    private String buzei;

    @ApiModelProperty("项目文本（行项目文本）")
    @JsonProperty("SGTXT")
    private String sgtxt;

    @ApiModelProperty("分配编号")
    @JsonProperty("ZUONR")
    private String zuonr;

    @ApiModelProperty("外部合同号")
    @JsonProperty("XREF3")
    private String xref3;
}
