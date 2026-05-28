package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: AcctFilterVO
 * @Description: 查询待对账数据过滤类VO
 * @Author: yangmingrui
 * @CreateAt: 2024-7-30 14:55:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-7-30 14:55:01
 * @Comments: 待对账数据查询条件
 * @version: V1.0
 */
@Data
@ApiModel("待对账/物料分摊数据查询条件")
public class AcctFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("销售组织代码")
    private String salesOrg;

    @ApiModelProperty("客户代码")
    private String cust;

    @ApiModelProperty("事业部代码")
    private String bu;

    @ApiModelProperty("是否判断PGI日期")
    private int judgePgiDate;

    @ApiModelProperty("公司代码")
    private String bukrs;

    @ApiModelProperty("发票日期开始")
    private Date fkdatBegin;

    @ApiModelProperty("发票日期结束")
    private Date fkdatEnd;

    @ApiModelProperty(value = "是否允许直接开票Y是N否")
    private String isAllowDirectInvoice;
}
