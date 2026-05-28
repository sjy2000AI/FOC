package cn.wilmar.reimb.domain.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version 1.0
 * @description: 支付任务池余额相关信息
 * @date 2024年12月31日 10:21
 */
@ApiModel("支付任务池余额相关信息")
@Data
public class MultiBalanceResultVo {
    private Map<String, BigDecimal> nstcBalanceMap;
    private List<MultiBalance> balanceList;
    private List<String> errorMsgs;

}
