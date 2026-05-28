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
 * @ClassName: RelateReturnResultVO
 * @Description: 关联返还确认结果信息
 * @Author: yangmingrui
 * @CreateAt: 2025-08-27 21:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-27 21:40
 * @Comments: 关联返还确认结果信息
 * @version: V1.0
 */
@Data
@ApiModel("关联返还确认结果信息")
public class RelateReturnResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "操作类型", notes = "SAVE：保存关联返还信息；DELE：删除关联返还信息")
    private String operateType;

    @ApiModelProperty(value = "勾选的票折数据")
    private List<DiffFormBillItem> billItems;

    @ApiModelProperty(value = "关联返还数据")
    private List<RelateReturnData> relateList;
}
