package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * SAP推送的RV单信息-客户无明细
 */
@TableName(value ="stac_form_rv_kunnr_no_detail")
@Data
public class StacFormRvKunnrNoDetail implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    private String businessId;

    /**
     * 行项目号
     */
    private Integer rvId;

    /**
     * 公司代码
     */
    private String bukrs;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 客户
     */
    private String kunnr;

    /**
     * 信贷范围
     */
    private String kkber;

    /**
     * 事业部
     */
    private String bu;

    /**
     * rv单号码
     */
    private String xblnr;

    /**
     * 记账日期
     */
    private Date jzdat;

    /**
     * 未清凭证记账日期
     */
    private Date budat;

    /**
     * rv单剩余金额
     */
    private BigDecimal wrbtrrv;

    /**
     * 银行流水金额
     */
    private BigDecimal amount;

    /**
     * 银行流水号
     */
    private String bankrefid;

    /**
     * 会计凭证编号
     */
    private String belnr;

    /**
     * 会计凭证中的行项目数
     */
    private String buzei;

    /**
     * 记账日期年份
     */
    private String jzdatYear;

    /**
     * br单号
     */
    private String accno;

    /**
     * 项目文本
     */
    private String sgtxt;

    /**
     * 币种
     */
    private String waers;

    /**
     * 会计年度
     */
    private String gjahr;

    /**
     * 特殊总帐标识
     */
    private String umskz;

    /**
     * 回款明细信息来源
     */
    private String inforSources;

    /**
     * 清账方式
     */
    private String cam;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 清账状态;清账状态1已清账，0未清账
     */
    private String stacStatus;

    /**
     * 1共享操作，0共享不可操作
     */
    private Integer fsscChack;

    /**
     * 1业务操作，0业务不可操作
     */
    private Integer busChack;

    /**
     * 款项合并原业务单据号
     */
    private String originalBusId;

    /**
     * 子流程编号
     */
    private String subProcBusid;

    /**
     * 主流程RV单主键id
     */
    private Long originalId;

    /**
     * 附件编号
     */
    private String attachmentId;

    /**
     * 附件数量
     */
    private Integer attachmentNum;

    /**
     * 调用SAP服务时传送的行号
     */
    private String toeccLinenum;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}