package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ManualInvoiceSubmitDTO
 * @Description: 人工开票流程提交金税开票DTO
 * @Author: yangmingrui
 * @CreateAt: 2026-02-10 10:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-10 10:27
 * @Comments: 人工开票流程提交金税开票DTO
 * @version: V1.0
 */
@ApiModel(description = "人工开票流程提交金税开票DTO")
@Data
public class ManualInvoiceSubmitDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务ID")
    private String businessId;
    @ApiModelProperty(value = "SAP数据列表")
    private List<AcrcFormSapData> sapList;
    @ApiModelProperty(value = "卖场数据列表")
    private List<AcrcFormMarketData> mktList;

}
