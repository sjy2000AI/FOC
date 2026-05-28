package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果-交易行与ocr的关系维护对象 work_document_audit_result_expenseline_ocr_link
 * 
 * @author kongjie
 * @date 2024-01-02
 */
@Data
public class DocumentAuditResultExpenselineOcrLink extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentId;

    // 推送次数
    private Integer pushTimes;

    /** 交易行id */
    @Excel(name = "交易行id")
    private String checkpointId;

    /** 发票名 */
    @Excel(name = "发票名")
    private String invoiceName;

    @Excel(name = "附件地址")
    private String fileUrl;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

}
