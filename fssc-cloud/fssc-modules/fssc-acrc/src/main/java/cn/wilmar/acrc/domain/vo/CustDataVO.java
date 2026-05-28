package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: CustDataVo
 * @Description: 查询客户数据VO
 * @Author: yangmingrui
 * @CreateAt: 2024-01-12 10:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-12 10:30
 * @Comments: 查询客户对账数据条件类
 * @version: V1.0
 */
@Data
@ApiModel("查询客户数据VO")
public class CustDataVO extends BaseBatchVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("是否对账标记：1-是；0-否")
    private int isAcct;

    @ApiModelProperty("推送时间")
    private Date pushTime;

}
