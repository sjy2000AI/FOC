package cn.wilmar.work.domain;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果-ocr详细数据对象 work_document_audit_result_ocrdetail
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Data
public class DocumentAuditResultOcrdetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    // 单据号
    private String documentNumber;

    // 推送次数
    private Integer pushTimes;

    /** ocr主数据id */
    @Excel(name = "ocr主数据id")
    private String ocrId;

    /** 不含税金额 */
    @Excel(name = "不含税金额")
    private BigDecimal amountNoTax;

    /** 含税金额 */
    @Excel(name = "含税金额")
    private BigDecimal amountWithTax;

    /** 税额 */
    @Excel(name = "税额")
    private BigDecimal taxAmount;

    /** 税率 */
    @Excel(name = "税率")
    private String taxRate;

    /** 货物名称 */
    @Excel(name = "货物名称")
    private String cargoName;

    /** 数量 */
    @Excel(name = "数量")
    private String quantity;

    /** 单位 */
    @Excel(name = "单位")
    private String quantityUnit;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

}
