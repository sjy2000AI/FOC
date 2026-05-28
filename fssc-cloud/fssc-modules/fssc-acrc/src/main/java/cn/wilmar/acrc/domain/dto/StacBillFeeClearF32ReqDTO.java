package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 账扣费用-错扣/暂扣款返还清账接口请求报文 (unpaidClearF32)
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeClearF32ReqDTO", description = "错扣/暂扣款返还清账接口请求报文")
@Data
public class StacBillFeeClearF32ReqDTO {

    @ApiModelProperty("申请单号（业务单号）")
    @JsonProperty("IM_NUM")
    private String imNum;

    @ApiModelProperty("清账日期 格式：yyyyMMdd")
    @JsonProperty("IM_BUDAT")
    private String imBudat;

    @ApiModelProperty("公司代码")
    @JsonProperty("IM_BUKRS")
    private String imBukrs;

    @ApiModelProperty("流程类型编码")
    @JsonProperty("IM_PROCTYP")
    private String imProctyp;

    @ApiModelProperty("清账行项目列表")
    @JsonProperty("IT_ITEM")
    private List<StacBillFeeClearF32ItemDTO> itItem;
}
