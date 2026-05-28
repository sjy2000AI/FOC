package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: VoucherStatusDTO
 * @Description: 凭证状态
 * @Author: yangmingrui
 * @CreateAt: 2026-01-08 10:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-01-08 10:27
 * @Comments: 凭证状态
 * @version: V1.0
 */
@ApiModel("凭证状态")
@Data
public class VoucherStatusDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("凭证类型")
    @Alias("CTYPE")
    private String cType;

    @ApiModelProperty("凭证状态明细")
    @Alias("IT_IMPORT")
    private List<VoucherStatusDetailDTO> itImport;
}
