package cn.wilmar.reimb.domain.vo;

import cn.hutool.core.date.DateUtil;
import com.ruoyi.common.security.utils.SecurityUtils;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * @author zhouming
 * @version 1.0
 * @description: 支付任务池操作信息
 * @date 2024年12月31日 10:21
 */
@Data
@ApiModel("支付任务池操作信息")
public class PaymentPoolOptVo {
    private String businessId;
    private String itemNo;
    private String seq;
    private String paymentDate;
    private String paymentMethod;
    private String modifiedBy;
    private String modifiedByTxt;
    private String modifiedAt;
    private String backReason;
    private String reason;

}
