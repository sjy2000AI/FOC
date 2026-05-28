package cn.wilmar.acrc.domain.dto;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: EPM可关联报销单数据DTO
 * @Author: xinpu
 * @Date: 2026-03-25
 * @Version: v1.0
 **/
@Data
@ApiModel("EPM可关联报销单数据DTO")
public class EpmAccountDeductionFormDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("EPM单号")
    private String businessId;

    @ApiModelProperty("付款方式编码")
    private String paymentMethod;

    @ApiModelProperty("付款方式描述")
    private String paymentMethodTxt;

    @ApiModelProperty("活动单编号")
    private String applyNo;

    @ApiModelProperty("开始日期")
    private String actvStartDate;

    @ApiModelProperty("结束日期")
    private String actvEndDate;

    @ApiModelProperty("促销目录类别编码")
    private String salesCategoryId;

    @ApiModelProperty("促销目录类别描述")
    private String salesCategoryTxt;

    @ApiModelProperty("账扣凭证信息")
    private List<MeOutstandDetail> meOutstandDetail;

    @ApiModelProperty("明细信息")
    private List<MeFeeDetail> meFeeDetail;

    /**
     * 账扣凭证信息明细
     */
    @Data
    @ApiModel("账扣凭证信息明细")
    public static class MeOutstandDetail implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("公司编码")
        private String companyCode;

        @ApiModelProperty("凭证号")
        private String voucherNo;

        @ApiModelProperty("凭证行项目号")
        private String voucherItemNo;

        @ApiModelProperty("财年")
        private String voucherYear;

        @ApiModelProperty("可核销金额")
        private BigDecimal verbleAmount;

        @ApiModelProperty("本次核销金额")
        private BigDecimal verAmount;
    }

    /**
     * 费用投入小类/产线明细
     */
    @Data
    @ApiModel("费用投入小类/产线明细")
    public static class MeFeeDetail implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        @ApiModelProperty("EPM返回的明细id")
        private String itemFeeId;

        @ApiModelProperty("ACT/CBPA 明细编码-EPM返回的明细编号")
        @Alias("itemFeeNo")
        private String applyDetailNo;

        @ApiModelProperty("产线ID")
        private String prdLine;

        @ApiModelProperty("产线编码")
        private String prdLineCode;

        @ApiModelProperty("产线描述")
        private String prdLineTxt;

        @ApiModelProperty("费用投入小类编码")
        private String littleClass;

        @ApiModelProperty("费用投入小类描述")
        private String littleClassTxt;

        @ApiModelProperty("归属项目组描述")
        private String projGroupTxt;

        @ApiModelProperty("月份")
        private String month;
    }
}
