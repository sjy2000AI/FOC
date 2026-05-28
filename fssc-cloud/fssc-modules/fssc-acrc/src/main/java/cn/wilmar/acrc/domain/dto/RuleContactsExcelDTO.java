package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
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
@NoArgsConstructor
public class RuleContactsExcelDTO extends BaseEntity implements Serializable {
    @Excel(name = "salesOrg", cellType = Excel.ColumnType.STRING, prompt = "*销售组织")
    private String salesOrg;
    @Excel(name = "bu", cellType = Excel.ColumnType.STRING, prompt = "*事业部")
    private String bu;
    @Excel(name = "customer", cellType = Excel.ColumnType.STRING, prompt = "*客户")
    private String customer;
    @Excel(name = "grpDesc", cellType = Excel.ColumnType.STRING, prompt = "集团")
    private String grpDesc;
    @Excel(name = "sysCode", cellType = Excel.ColumnType.STRING, prompt = "系统")
    private String sysCode;
    @Excel(name = "salesMan", cellType = Excel.ColumnType.STRING, prompt = "*业务员域账号")
    private String salesMan;
    @Excel(name = "salesManPhone", cellType = Excel.ColumnType.STRING, prompt = "*业务员电话")
    private String salesManPhone;
    @Excel(name = "contactsName", cellType = Excel.ColumnType.STRING, prompt = "*客户联系人姓名")
    private String contactsName;
    @Excel(name = "contactsPhone", cellType = Excel.ColumnType.STRING, prompt = "客户联系人电话")
    private String contactsPhone;
    @Excel(name = "contactsEmail", cellType = Excel.ColumnType.STRING, prompt = "客户联系人邮箱")
    private String contactsEmail;
    @Excel(name = "isTax", cellType = Excel.ColumnType.STRING, prompt = "*接收税票")
    private String isTax;
    @Excel(name = "isInquirer", cellType = Excel.ColumnType.STRING, prompt = "*接收询证")
    private String isInquirer;

    private int rowNum;
}