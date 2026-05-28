package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 账扣费用-修改会计凭证接口请求报文
 * <p>
 * 对应 RFC: ZRFC_EPM3_DOCUMENT_CHANGE
 * </p>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeDocumentChangeReqDTO", description = "账扣费用-修改会计凭证接口请求报文")
@Data
public class StacBillFeeDocumentChangeReqDTO {

    @ApiModelProperty("每笔凭证的唯一ID (IN_INTID)")
    @JsonProperty("IN_INTID")
    private String inIntid;

    @ApiModelProperty("修改会计凭证数据列表 (IT_IMPORT, ZSAR0061)")
    @JsonProperty("IT_IMPORT")
    private List<StacBillFeeDocumentChangeItemDTO> itImport;
}
