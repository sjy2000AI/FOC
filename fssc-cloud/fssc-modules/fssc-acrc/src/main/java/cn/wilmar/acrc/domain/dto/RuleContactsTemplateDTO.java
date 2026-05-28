package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @Description: 导入模板封装bean
 * @Author: guofeng5
 * @CreateAt: 2024-01-08 17:30
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-08 17:30
 * @Comments: 业务员、联系人信息导入模板封装bean
 * @version: V1.0
 */
@Data
@ExcelIgnoreUnannotated
@NoArgsConstructor
public class RuleContactsTemplateDTO extends BaseEntity implements Serializable {
    @ExcelProperty(value = "*销售组织")
    private String salesOrg;
    @ExcelProperty(value = "*事业部")
    private String bu;
    @ExcelProperty(value = "*客户")
    private String customer;
    @ExcelIgnore
    private String grpDesc;
    @ExcelIgnore
    private String sysCode;
    @ExcelProperty(value = "*业务员域账号")
    private String salesMan;
    @ExcelProperty(value = "*业务员电话")
    private String salesManPhone;
    @ExcelProperty(value = "*客户联系人姓名")
    private String contactsName;
    @ExcelProperty(value = "客户联系人电话")
    private String contactsPhone;
    @ExcelProperty(value = "客户联系人邮箱")
    private String contactsEmail;
    @ExcelProperty(value = "*接收税票")
    private String isTax;
    @ExcelProperty(value = "*接收询证")
    private String isInquirer;
    @ExcelIgnore
    private int rowNum;
}