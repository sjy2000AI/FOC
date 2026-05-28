package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: AcrcCustDataForm
 * @Description: 对账平台客户数据Form类
 * @Author: yangmingrui
 * @CreateAt: 2024-12-11 14:54:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-11 14:54:35
 * @Comments: 用于接收客户对账数据
 * @version: V1.0
 */
@Data
public class AcrcCustDataFormDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "收退货结算单信息")
    private List<CustDataTemplate> stExcelList;

    @ApiModelProperty(value = "折让费用信息")
    private List<AcrcFormDiscountFeeDTO> dfExcelList;

    @ApiModelProperty(value = "收退货结算单信息")
    private List<AcrcFormSettlementData> stList;

    @ApiModelProperty(value = "折让费用信息")
    private List<AcrcFormDiscountFee> dfList;
}
