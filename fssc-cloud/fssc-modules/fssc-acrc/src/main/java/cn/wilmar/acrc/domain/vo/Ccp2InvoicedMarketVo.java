package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.Data;
import org.springframework.core.annotation.Order;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: CCP2已开票卖场数据查询条件
 * @Author: xinpu
 * @Date: 2024-08-16 15:58
 * @Version: v1.0
 **/
@ApiModel(value = "Ccp2InvoicedMarketVo", description = "CCP2已开票卖场数据查询条件")
@Data
public class Ccp2InvoicedMarketVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiParam(name = "salesOrg", value = "销售组织", required = true)
    @NotBlank(message = "{salesOrg}{canNotEmpty}")
    @Order(1)
    String salesOrg;
    @ApiParam(name = "bu", value = "事业部", required = true)
    @NotBlank(message = "{bu}{canNotEmpty}")
    @Order(2)
    String bu;
    @ApiParam(name = "customer", value = "客户编码", required = true)
    @NotBlank(message = "{customer}{canNotEmpty}")
    @Order(3)
    String customer;
    @ApiParam(name = "dateFrom", value = "日期从", required = true)
    @NotNull(message = "{dateFrom}{canNotEmpty}")
    @Order(4)
    Date dateFrom;
    @ApiParam(name = "dateTo", value = "日期到", required = true)
    @NotNull(message = "{dateTo}{canNotEmpty}")
    @Order(5)
    Date dateTo;
}