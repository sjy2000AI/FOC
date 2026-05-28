package cn.wilmar.train.domain;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 记账失败对象 accounting_failure
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Data
public class AccountingFailure extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 年度月份 */
    @Excel(name = "YearMonth")
    private String YearMonth;

    /** 单据号 */
    @Excel(name = "DocumentNumber")
    private String DocumentNumber;

    /** 公司代码 */
    @Excel(name = "CompanyCode")
    private String CompanyCode;

    /** 五位代码 */
    @Excel(name = "FiveDigitCode")
    private String FiveDigitCode;

    /** 公司名称 */
    @Excel(name = "CompanyName")
    private String CompanyName;

    /** 责任人 */
    @Excel(name = "PersonResponsible")
    private String PersonResponsible;

    /** 分值 */
    @Excel(name = "Score")
    private Long Score;

    /** 扣分事项 */
    @Excel(name = "DeductionItem")
    private String DeductionItem;

    /** 备注 */
    @Excel(name = "Remarks")
    private String Remarks;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
