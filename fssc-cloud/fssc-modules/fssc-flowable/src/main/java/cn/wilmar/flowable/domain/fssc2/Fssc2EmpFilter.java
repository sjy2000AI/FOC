package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2EmpFilter
 * @Description: 2.0员工查询条件
 * @Author: yangmingrui
 * @CreateAt: 2025-04-27 20:45
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-27 20:45
 * @Comments: 2.0员工查询条件
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0员工查询条件", description = "2.0员工查询条件")
public class Fssc2EmpFilter implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "员工工号")
    private String empId;

    @ApiModelProperty(value = "员工姓名")
    private String empName;

    @ApiModelProperty(value = "部门代码")
    private String deptId;

    @ApiModelProperty(value = "部门名称")
    private String deptName;

    @ApiModelProperty(value = "最大显示数量")
    private int maxHint;

}
