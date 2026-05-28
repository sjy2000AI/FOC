package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ConfirmationContactTemplate
 * @Description: 询证对接人配置表模板类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-21 16:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-21 16:02
 * @Comments: 询证对接人配置表模板类
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ExcelIgnoreUnannotated
@ApiModel(value = "询证对接人配置表模板类", description = "询证对接人配置表模板类")
public class ConfirmationContactTemplate extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "公司代码", notes = "公司代码")
    @ExcelProperty(value = "公司")
    private String bukrs;

    @ApiModelProperty(value = "询证邮寄地址", notes = "询证邮寄地址")
    @ExcelProperty(value = "询证邮寄地址")
    private String contactsAddress;

    @ApiModelProperty(value = "我司询证接收人", notes = "我司询证接收人（域账号）")
    @ExcelProperty(value = "我司询证接收人")
    private String empId;

}
