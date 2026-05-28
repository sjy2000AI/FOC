package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.TBpmContractTermHead;
import cn.wilmar.acrc.domain.TBpmContractTermItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: TBpmContractTermFormVO
 * @Description: 合同调整冲销计提流程表单VO
 * @Author: yangmingrui
 * @CreateAt: 2025-07-17 21:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-07-17 21:10
 * @Comments: 合同调整冲销计提流程表单VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "合同调整冲销计提流程表单")
public class TBpmContractTermFormVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头")
    private TBpmContractTermHead header;

    @ApiModelProperty(value = "行项目")
    private List<TBpmContractTermItem> items;
}
