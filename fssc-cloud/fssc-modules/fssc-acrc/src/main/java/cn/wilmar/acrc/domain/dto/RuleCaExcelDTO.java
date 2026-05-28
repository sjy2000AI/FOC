package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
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
@NoArgsConstructor
public class RuleCaExcelDTO extends BaseEntity implements Serializable {
    @Excel(name = "salesOrg", cellType = Excel.ColumnType.STRING, prompt = "*销售组织")
    private String salesOrg;
    @Excel(name = "bu", cellType = Excel.ColumnType.STRING, prompt = "*事业部")
    private String bu;
    @Excel(name = "customer", cellType = Excel.ColumnType.STRING, prompt = "*客户")
    private String customer;
    @Excel(name = "kkber", cellType = Excel.ColumnType.STRING, prompt = "*信贷范围")
    private String kkber;
    @Excel(name = "avCredit", cellType = Excel.ColumnType.STRING, prompt = "*客户属性")
    private String avCredit;
    @Excel(name = "inforSources", cellType = Excel.ColumnType.STRING, prompt = "*回款明细信息来源")
    private String inforSources;
    @Excel(name = "triggerProcess", cellType = Excel.ColumnType.STRING, prompt = "是否触发回款流程")
    private String triggerProcess;
    @Excel(name = "cam", cellType = Excel.ColumnType.STRING, prompt = "*清账方式")
    private String cam;
    @Excel(name = "stacWaitTime", cellType = Excel.ColumnType.NUMERIC, prompt = "录款后等待匹配时长（h）")
    private BigDecimal stacWaitTime;
}