package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import javax.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 回款明细邮件结构化数据
 *
 * @author zhouming
 * @TableName stac_email_pay_detail
 */
@TableName(value = "stac_email_pay_detail")
@Data
public class StacEmailPayDetail extends BaseEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    @Positive(message = "id{biggerThanZero}")
    private Long id;
    /**
     *
     */
    @Excel(name = "RV单记账日期")
    private Date jzdat;
    /**
     * 付款总金额
     */
    @Excel(name = "付款总金额")
    private BigDecimal fkzje;
    /**
     * 金税发票号
     */
    @Excel(name = "金税发票号")
    private String fph;
    /**
     * 金税发票日期
     */
    @Excel(name = "金税发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fprq;
    /**
     * 金税发票金额
     */
    @Excel(name = "金税发票金额")
    private BigDecimal fpje;
    /**
     * 销售组织
     */
    @Excel(name = "销售组织")
    private String vkorg;
    @Excel(name = "销售组织名称")
    private String vtext;
    @Excel(name = "客户号")
    private String kunnr;
    @Excel(name = "客户名称")
    private String kunnrName;

    @Excel(name = "结算单号")
    private String docNo;

    @Excel(name = "邮件发送日期")
    private Date mailSentTime;
    /**
     * 邮件发件人
     */
    @Excel(name = "邮件发件人")
    private String mailSender;
    /**
     * 邮件主题
     */
    @Excel(name = "邮件主题")
    private String mailSubject;
    /**
     * 邮件网页链接
     */
    @Excel(name = "邮件网页链接")
    private String mailWebLink;
    /**
     * 数据状态（0 未清账、1 已清账、2 已删除、3 数据异常）
     */
    @Excel(name = "数据状态（0 未清账、1 已清账、2 已删除、3 数据异常）")
    private String status;
    @Excel(name = "异常原因")
    private String errorMsg;
    @TableField(exist = false)
    private String statusTxt;
    /**
     * 清账单据号
     */
    @Excel(name = "清账单据号")
    private String stacBusinessId;
    /**
     * 删除人
     */
    @Excel(name = "删除人")
    private String deleteBy;
    @Excel(name = "删除日期")
    private Date deleteTime;
    /**
     * 删除原因
     */
    @Excel(name = "删除原因")
    private String deleteReason;
    /**
     * 金税发票日期查询条件
     */
    @TableField(exist = false)
    private Date fprqBegin;
    @TableField(exist = false)
    private Date fprqEnd;
    /**
     * 邮件信息查询条件
     */
    @TableField(exist = false)
    private String mailInfo;
    @Excel(name = "附件key(S3/OSS会用到)")
    private String fileKey;
    @Excel(name = "附件名称")
    private String fileName;
    @Excel(name = "附件大小")
    private Long fileSize;
    @Excel(name = "附件类型")
    private String fileType;

}
