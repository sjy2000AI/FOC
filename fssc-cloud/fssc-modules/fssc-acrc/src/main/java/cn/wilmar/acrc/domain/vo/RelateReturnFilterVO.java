package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormBillItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: RelateReturnFilterVO
 * @Description: 关联返还查询条件VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-26 20:48
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-26 20:48
 * @Comments: 关联返还查询条件VO
 * @version: V1.0
 */
@Data
@ApiModel("关联返还查询条件VO")
public class RelateReturnFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "单据号")
    private String businessId;

    @ApiModelProperty(value = "关联单据号")
    private String relateBizId;

    @ApiModelProperty(value = "关联事业部")
    private String relateBu;

    @ApiModelProperty(value = "勾选的业务差异明细")
    private List<DiffFormBillItem> item;

    @ApiModelProperty(value = "操作类型", notes = "SHOW：查看已关联返还信息，空：查询所有可关联返还信息")
    private  String searchType;
}
