package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: AcrcFormRuleContactsDto
 * @Description: 按公司代码加载业务员信息
 * @Author: guofeng5
 * @CreateAt: 2024-01-08 8:57
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-08 8:57
 * @Comments: 返回业务员编号，业务员姓名，电话
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AcrcFormRuleContactsDTO", description = "返回业务员编号，业务员姓名，电话")
public class AcrcFormRuleContactsDTO {

    /**
     * 业务员员工编号
     */
    @ApiModelProperty(value = "业务员员工编号",notes = "业务员员工编号")
    private String contactsEmpId;
    /**
     * 业务员名称
     */
    @ApiModelProperty(value = "业务员名称",notes = "业务员名称")
    private String contactsName;

    /**
     * 联系人电话
     */
    @ApiModelProperty(value = "联系人电话",notes = "联系人电话")
    private String contactsPhone;
}