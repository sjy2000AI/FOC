package cn.wilmar.acrc.domain.rfc;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: VoucherStatusResponseDTO
 * @Description: 凭证状态返回结果DTO
 * @Author: yangmingrui
 * @CreateAt: 2026-01-08 21:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-01-08 21:07
 * @Comments: 凭证状态返回结果DTO
 * @version: V1.0
 */
@ApiModel("凭证状态返回结果")
@Data
public class VoucherStatusResponseDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "消息类型", notes = "S 成功,E 错误")
    @JsonProperty("EM_TYPE")
    private String emType;

    @ApiModelProperty("消息文本")
    @JsonProperty("EM_MSG")
    private String emMsg;

    @ApiModelProperty("未清理凭证列表")
    @JsonProperty("IT_NOCLEAR")
    private List<VoucherStatusResponseDetailDTO> itNoClear;

}
