package cn.wilmar.reimb.domain.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: 支付任务池修改信息
 * @date 2024年12月31日 10:21
 */
@Data
@ApiModel("支付任务池修改信息")
public class PaymentPoolModifyVo {
    private PaymentPoolOptVo optPoolInfo;
    private List<PaymentPoolVo> optPoolList;
    private MultiBalanceResultVo balanceInfo;

}
