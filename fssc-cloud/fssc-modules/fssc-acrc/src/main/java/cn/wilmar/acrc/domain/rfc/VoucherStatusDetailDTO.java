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
 * @ClassName: VoucherStatusDetailDTO
 * @Description: 凭证状态明细
 * @Author: yangmingrui
 * @CreateAt: 2026-01-08 9:46
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-01-08 9:46
 * @Comments: 凭证状态明细
 * @version: V1.0
 */
@ApiModel("凭证状态明细")
@Data
public class VoucherStatusDetailDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("凭证编号")
    @Alias("BUKRS")
    private String bukrs;

    @ApiModelProperty(value = "供应商编号", notes = "客户代码")
    @Alias("LIFNR")
    private String lifnr;
}
