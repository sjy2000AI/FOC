package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: MergeAcctDataVO
 * @Description: 合并对账数据VO
 * @Author: yangmingrui
 * @CreateAt: 2025-05-12 22:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-12 22:01
 * @Comments: 合并对账数据VO
 * @version: V1.0
 */
@ApiModel(value = "MergeAcctDataVO", description = "合并对账数据VO")
@Data
public class MergeAcctDataVO implements Serializable  {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "单据号", notes = "当前流程的单据号")
    private String businessId;

    @ApiModelProperty(value = "批次号", notes = "当前流程对应的对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "合并对账数据", notes = "勾选的对账批次号list")
    private List<String> mergeList;
}
