package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.StacFormHkInvoice;
import cn.wilmar.acrc.domain.dto.AcrcStacForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: AutoStacFormVO
 * @Description: 自动清账表单VO
 * @Author: yangmingrui
 * @CreateAt: 2024-11-26 17:54
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-26 17:54
 * @Comments: 自动清账表单VO
 * @version: V1.0
 */
@Data
public class AutoStacFormVO extends AcrcStacForm {

    @ApiModelProperty(value = "回款发票信息")
    private List<StacFormHkInvoice> hkList;

    @ApiModelProperty(value = "邮件解析的回款信息")
    private List<StacEmailPayDetail> emailList;

    @ApiModelProperty(value = "回款明细获取流程-发票信息")
    private List<AcrcFormPaymentCollectionInvoice> invoiceList;

    @ApiModelProperty(value = "回款明细获取流程-账扣信息")
    private List<AcrcFormPaymentCollectionZk> zkList;


}
