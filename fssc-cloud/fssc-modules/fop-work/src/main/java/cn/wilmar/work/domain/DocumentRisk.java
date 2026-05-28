package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 单据风险等级对象 work_document_risk
 * 
 * @author kongjie
 * @date 2023-11-20
 */
@Data
public class DocumentRisk extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String flowtype;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businesstype;

    /** 费用小类 */
    @Excel(name = "费用小类")
    private String costClass;

    /** 单据风险等级 */
    @Excel(name = "单据风险等级")
    private String documentRisk;

    /** 风险点 */
    @Excel(name = "风险点")
    private String describeRisk;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

}
