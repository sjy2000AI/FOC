package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: LoanInvoiceInputDTO
 * @Description: 借贷项获取系统发票接口输入参数
 * @Author: yangmingrui
 * @CreateAt: 2025-03-06 21:04
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-06 21:04
 * @Comments: 借贷项获取系统发票接口输入参数类
 * @version: V1.0
 */
@Data
public class LoanInvoiceInputDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 销售组织
     */
    @JsonProperty("IM_VKORG")
    @Alias("IM_VKORG")
    private String imVkorg;

    /**
     * 售达方
     */
    @JsonProperty("IM_KUNNR")
    @Alias("IM_KUNNR")
    private String imKunnr;

    /**
     * 出具发票日期从
     */
    @JsonProperty("IM_FKDAT_F")
    @Alias("IM_FKDAT_F")
    private String imFkdatF;

    /**
     * 出具发票日期至
     */
    @JsonProperty("IM_FKDAT_T")
    @Alias("IM_FKDAT_T")
    private String imFkdatT;

    /**
     * 物料
     */
    @JsonProperty("IM_MATNR")
    @Alias("IM_MATNR")
    private String imMatnr;

    /**
     * 系统发票
     */
    @JsonProperty("IM_VBELNFP")
    @Alias("IM_VBELNFP")
    private String imVbelnfp;

    /**
     * 信贷控制范围
     */
    @JsonProperty("IM_KKBER")
    @Alias("IM_KKBER")
    private String imKkber;

    /**
     * 分销渠道
     */
    @JsonProperty("IM_VTWEG")
    @Alias("IM_VTWEG")
    private String imVtweg;

    /**
     * 业务原因标记（'X'，‘’）如果‘’不取发票类型20，21
     */
    @JsonProperty("IM_FLAG")
    @Alias("IM_FLAG")
    private String imFlag;
}
