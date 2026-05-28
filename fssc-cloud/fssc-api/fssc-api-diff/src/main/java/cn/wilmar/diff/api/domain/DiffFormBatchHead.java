package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 对账业务表头数据
 * @Author: xinpu
 * @Date: 2024-01-16 15:01
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormBatchHead", description = "对账业务表头数据")
@TableName(value = "diff_form_batch_head")
@Data
public class DiffFormBatchHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "销售组织")
    private String salesOrg;

    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    @ApiModelProperty(value = "客户")
    private String cust;

    @ApiModelProperty(value = "客户名称")
    private String custTxt;

    @ApiModelProperty(value = "集团")
    private String grp;

    @ApiModelProperty(value = "集团名称")
    private String grpTxt;

    @ApiModelProperty(value = "系统")
    private String sys;

    @ApiModelProperty(value = "系统名称")
    private String sysTxt;

    @ApiModelProperty(value = "对账方式")
    private String balanceAccountRule;

    @ApiModelProperty(value = "对账方式描述")
    private String balanceAccountRuleTxt;

    @ApiModelProperty(value = "对账比较金额")
    private String balanceAmountType;

    @ApiModelProperty(value = "对账比较金额描述")
    private String balanceAmountTypeTxt;

    @ApiModelProperty(value = "数量单位比较", notes = "吨，箱，最小单位和提单单位")
    private String isCompareAmount;

    @ApiModelProperty(value = "客户组3编码")
    private String kvgr3;

    @ApiModelProperty(value = "销售地区编码")
    private String bzirk;

    @ApiModelProperty(value = "虚拟销售组织")
    private String virtualVkorg;

    @ApiModelProperty(value = "前置流程标识", notes = "0-非前置流程，1-前置流程")
    private Integer advance;

    @ApiModelProperty(value = "差异总金额")
    private BigDecimal totalDiff;

    @ApiModelProperty(value = "低验总金额")
    private BigDecimal totalDiffLow;


    @ApiModelProperty(value = "尾差外低验总金额")
    private BigDecimal totalDiffLowNotail;


    @ApiModelProperty(value = "特价时间差总金额")
    private BigDecimal totalDiffSotime;


    @ApiModelProperty(value = "退货差异总金额")
    private BigDecimal totalDiffReturn;


    @ApiModelProperty(value = "做单有误总金额")
    private BigDecimal totalDiffErrOrder;


    @ApiModelProperty(value = "价格有误总金额")
    private BigDecimal totalDiffErrPrice;

    @ApiModelProperty(value = "真实错扣总金额")
    private BigDecimal totalDiffRealError;

}