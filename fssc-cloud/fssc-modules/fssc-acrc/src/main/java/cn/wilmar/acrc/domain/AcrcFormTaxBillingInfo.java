package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 金税开票信息
 *
 * @author yangmingrui
 * @TableName acrc_form_tax_billing_info
 */
@TableName(value = "acrc_form_tax_billing_info")
@Data
public class AcrcFormTaxBillingInfo extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 对账批次号
     */
    private String batchNo;
    /**
     * 销售组织
     */
    private String vkorg;
    /**
     * 销售组织名称
     */
    private String vtext;
    /**
     * 流水号
     */
    private String zno;
    /**
     * 流水号行项目
     */
    private String zposnr;
    /**
     * 开票凭证
     */
    private String vbelnfp;
    /**
     * 出具发票项目
     */
    private String posnr;
    /**
     * 全电VAT号码
     */
    private String vatnum;
    /**
     * 发票类型
     */
    private String btype;
    /**
     * VAT类别号
     */
    private String zno1;
    /**
     * 发票批号
     */
    private String zno2;
    /**
     * 开具增值税发票日期
     */
    private String zivdate;
    /**
     * SAP发票类型
     */
    private String sapbtype;
    /**
     * 报表状态
     */
    private String bstatus;
    /**
     * VAT状态
     */
    private String vatsta;
    /**
     * VAT金额
     */
    private BigDecimal vatnetwr;
    /**
     * VAT税额
     */
    private BigDecimal ymwsbp;
    /**
     * 红字发票对应的正项VAT号
     */
    private String vatco;
    /**
     * 是否已被红冲
     */
    private String vatsfhc;
    /**
     * 售达方
     */
    private String kunag;
    /**
     * 客户名称
     */
    private String name1;
    /**
     * 销售业务线编码
     */
    private String yline;
    /**
     * 公司代码
     */
    private String zbukrs;
    /**
     * 结算单号
     */
    private String docNo;
}
