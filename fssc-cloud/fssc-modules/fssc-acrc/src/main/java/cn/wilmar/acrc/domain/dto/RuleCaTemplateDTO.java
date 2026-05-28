package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: RuleCaExcelDTO
 * @Description: 导入模板封装bean
 * @Author: guofeng5
 * @CreateAt: 2024-01-08 18:19
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-08 18:19
 * @Comments: 清账规则信息导入模板封装bean
 * @version: V1.0
 */
@Data
@ExcelIgnoreUnannotated
@NoArgsConstructor
public class RuleCaTemplateDTO extends BaseEntity implements Serializable {
    @ExcelProperty(value = "*销售组织")
    private String salesOrg;
    @ExcelProperty(value = "*事业部")
    private String bu;
    @ExcelProperty(value = "*客户")
    private String customer;
    @ExcelProperty(value = "*信贷范围")
    private String kkber;
    @ExcelProperty(value = "*客户属性")
    private String avCredit;
    @ExcelProperty(value = "*回款明细信息来源")
    private String inforSources;
    @ExcelIgnore
    private String triggerProcess;
    @ExcelProperty(value = "*清账方式")
    private String cam;
    @ExcelProperty(value = "录款后等待匹配时长（h）")
    private BigDecimal stacWaitTime;
}