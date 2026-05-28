package cn.wilmar.train.domain;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退单率对象 return_rate
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Data
public class ReturnRate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 年度月份 */
    @Excel(name = "YearMonth")
    private String YearMonth;

    /** 企业性质 */
    @Excel(name = "BusinessNature")
    private String BusinessNature;

    /** 公司代码 */
    @Excel(name = "CompanyCode")
    private String CompanyCode;

    /** 公司名称 */
    @Excel(name = "CompanyName")
    private String CompanyName;

    /** 单据类型 */
    @Excel(name = "DocumentType")
    private String DocumentType;

    /** 最终退单量 */
    @Excel(name = "FinalReturnVolume")
    private Long FinalReturnVolume;

    /** 单据量 */
    @Excel(name = "TotalDocumentVolume")
    private Long TotalDocumentVolume;

    /** 退单量 */
    @Excel(name = "ReturnRate")
    private BigDecimal ReturnRate;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
