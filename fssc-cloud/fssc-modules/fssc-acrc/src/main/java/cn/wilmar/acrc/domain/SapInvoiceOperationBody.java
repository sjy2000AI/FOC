package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceOperationBody
 * @Description: SAP发票操作Body
 * @Author: yangmingrui
 * @CreateAt: 2024-03-02 15:33
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-02 15:33
 * @Comments: SAP发票操作Body
 * @version: V1.0
 */
@Data
public class SapInvoiceOperationBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * actio
     */
    @Alias("ACTIO")
    private String actio;
    /**
     * itMain
     */
    @Alias("IT_MAIN")
    private List<SapInvoiceOperationDetail> itMain;
}
