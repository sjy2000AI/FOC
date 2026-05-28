package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: PaymentCollectionCustVO
 * @Description: 回款明细获取流程清账客户确认窗口VO
 * @Author: yangmingrui
 * @CreateAt: 2026-03-09 13:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-03-09 13:31
 * @Comments: 回款明细获取流程清账客户确认窗口VO
 * @version: V1.0
 */
@ApiModel(value = "PaymentCollectionCustVO", description = "回款明细获取流程清账客户确认窗口VO")
@Data
public class PaymentCollectionCustVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "可选择的清账客户列表")
    List<MasterData> stacCustList;

    @ApiModelProperty(value = "客户代码")
    private AcrcFormPaymentCollectionZk zkItem;

    @ApiModelProperty(value = "校验消息")
    private String checkMsg;

}
