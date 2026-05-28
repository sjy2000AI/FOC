package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: LoanInvoiceOutputDTO
 * @Description: 借贷项获取系统发票接口返回结果参数
 * @Author: yangmingrui
 * @CreateAt: 2025-03-06 21:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-06 21:47
 * @Comments: 借贷项获取系统发票接口返回结果参数
 * @version: V1.0
 */
@Data
public class LoanInvoiceOutputDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty("IT_ACCOUNT")
    @Alias("IT_ACCOUNT")
    private List<LoanInvoiceOutputDetailDTO> list;
}
