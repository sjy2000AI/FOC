package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ConfirmationQueryVO
 * @Description: 询证函查询条件VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-09 13:48
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-09 13:48
 * @Comments: 询证函查询条件VO
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@ApiModel("询证函查询条件VO")
public class ConfirmationQueryVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("公司代码")
    String bukrs;

    @ApiModelProperty("客户代码")
    String kunnr;

    @ApiModelProperty("截止日期")
    Date deadLine;

}
