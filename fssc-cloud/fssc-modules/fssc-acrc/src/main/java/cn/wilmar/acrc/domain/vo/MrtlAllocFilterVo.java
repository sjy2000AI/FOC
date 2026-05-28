package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 物料分摊查询Vo
 * @Author: zhoum
 * @Date: 2024年12月13日 14:25
 * @Version: v1.0
 **/
@ApiModel(value = "MrtlAllocFilterVo", description = "物料分摊查询Vo")
@Data
public class MrtlAllocFilterVo {
    @ApiModelProperty("对账批次号")
    @NotBlank(message = "对账批次号不能为空")
    private String batchNo;

    @ApiModelProperty("销售组织代码")
    @NotBlank(message = "销售组织代码不能为空")
    private String salesOrg;

    @ApiModelProperty("客户代码")
    @NotBlank(message = "客户代码不能为空")
    private String cust;

    @ApiModelProperty("事业部代码")
    @NotBlank(message = "事业部代码不能为空")
    private String bu;

    @ApiModelProperty("公司代码")
    private String bukrs;

    @ApiModelProperty("发票日期开始")
    private Date fkdatBegin;

    @ApiModelProperty("发票日期结束")
    private Date fkdatEnd;

    @ApiModelProperty("物料")
    private MultiVauleFilterVo mrtl;

    @ApiModelProperty("税率")
    private MultiVauleFilterVo tax;

    @ApiModelProperty("费用税率，排序用")
    private BigDecimal feeTax;

    @ApiModelProperty("系统发票")
    private MultiVauleFilterVo sysInvoice;

    @ApiModelProperty("物料号")
    private String matnr;

    @ApiModelProperty("信贷范围")
    private String kkber;

    @ApiModelProperty("分销渠道")
    private String vtweg;

    @ApiModelProperty("业务原因标记")
    private String flag;

}
