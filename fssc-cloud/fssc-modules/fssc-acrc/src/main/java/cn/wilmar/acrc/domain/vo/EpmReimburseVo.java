package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.Fssc2StacDeductionVoucher;
import cn.wilmar.acrc.domain.dto.EpmAccountDeductionFormDTO;
import cn.wilmar.mdm.api.domain.vo.CodeNameVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: EPM报销单数据Vo
 * @Author: xinpu
 * @Date: 2026-03-11 13:49
 * @Version: v1.0
 **/
@Data
@ApiModel("EPM报销单数据Vo")
public class EpmReimburseVo {
    @ApiModelProperty("EPM2.0的报销单号")
    private String reimbBusinessId;

    @ApiModelProperty("付款方式编码")
    private String paymentMethod;

    @ApiModelProperty("付款方式描述")
    private String paymentMethodTxt;
    
    @ApiModelProperty("报销单流程类型")
    private String procType;

    @ApiModelProperty("活动单编号")
    private String applyNo;
    
    @ApiModelProperty("ACT/CBPA明细编码")
    private String applyDetailNo;
    
    @ApiModelProperty("报销金额")
    private BigDecimal amount;
    
    @ApiModelProperty("产线ID")
    private String prdLine;

    @ApiModelProperty("产线编码")
    private String prdLineCode;

    @ApiModelProperty("产线描述")
    private String prdLineTxt;

    @ApiModelProperty("费用投入小类编码")
    private String littleClass;
    
    @ApiModelProperty("费用投入小类名称")
    private String littleClassTxt;

    @ApiModelProperty("归属项目组描述")
    private String projGroupTxt;
    
    @ApiModelProperty("付款方式")
    private String payType;
    
    @ApiModelProperty("审批状态")
    private String status;
    
    @ApiModelProperty("已关联标记")
    private boolean isRelated;

    @ApiModelProperty("本次占用金额")
    private BigDecimal currentAmount;

    @ApiModelProperty("剩余可用金额")
    private BigDecimal availableAmount;

    @ApiModelProperty("月份")
    private String month;

    @ApiModelProperty("账扣凭证信息")
    private List<Fssc2StacDeductionVoucher> meOutstandDetail;

    @ApiModelProperty("费用明细")
    private List<EpmAccountDeductionFormDTO.MeFeeDetail> meFeeList;
}