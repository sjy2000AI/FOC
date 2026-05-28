package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.rfc
 * @ClassName: LoanInvoiceOutputDetailDTO
 * @Description: 借贷项获取系统发票接口返回结果参数
 * @Author: yangmingrui
 * @CreateAt: 2025-03-06 21:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-06 21:22
 * @Comments: 借贷项获取系统发票接口返回结果类
 * @version: V1.0
 */
@Data
public class LoanInvoiceOutputDetailDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 系统发票
     */
    @JsonProperty("VBELNFP")
    @Alias("VBELNFP")
    private	String vbelnFp;

    /**
     * 开票日期
     */
    @JsonProperty("BILLINGDAY")
    @Alias("BILLINGDAY")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private	Date billingDay;

    /**
     * 物料
     */
    @JsonProperty("MATNR")
    @Alias("MATNR")
    private	String matnr;

    /**
     * 物料描述
     */
    @JsonProperty("MAKTX")
    @Alias("MAKTX")
    private	String maktx;

    /**
     * 销售数量
     */
    @JsonProperty("FKIMG")
    @Alias("FKIMG")
    private BigDecimal fkimg;

    /**
     * 销售单位
     */
    @JsonProperty("VRKME")
    @Alias("VRKME")
    private	String vrkme;

    /**
     * 货币码
     */
    @JsonProperty("WAERS")
    @Alias("WAERS")
    private	String waers;

    /**
     * 系统发票行项目
     */
    @JsonProperty("POSNR")
    @Alias("POSNR")
    private	BigDecimal posnr;

    /**
     * 信贷控制范围
     */
    @JsonProperty("KKBER")
    @Alias("KKBER")
    private	String kkber;

    /**
     * 开票类型
     */
    @JsonProperty("FKART")
    @Alias("FKART")
    private	String fkart;

    /**
     * 出具发票项目的凭证货币净值
     */
    @JsonProperty("NETWR")
    @Alias("NETWR")
    private	BigDecimal netwr;

    /**
     * 售达方
     */
    @JsonProperty("KUNNR_1")
    @Alias("KUNNR_1")
    private String kunnr1;

    /**
     * 送达方
     */
    @JsonProperty("KUNNR_2")
    @Alias("KUNNR_2")
    private String kunnr2;

    /**
     * 产品组
     */
    @JsonProperty("SPART")
    @Alias("SPART")
    private String spart;

    /**
     * 产品组描述
     */
    @JsonProperty("VTEXT")
    @Alias("VTEXT")
    private String vtext;

    /**
     * 厂编编码
     */
    @JsonProperty("CSCODE")
    @Alias("CSCODE")
    private String csCode;

    /**
     * 厂编描述
     */
    @JsonProperty("CSTEXT")
    @Alias("CSTEXT")
    private String csText;

    /**
     * 是否贸易订单
     */
    @JsonProperty("MYDD")
    @Alias("MYDD")
    private String mydd;

    /**
     * 销售组织
     */
    @JsonProperty("VKORG")
    @Alias("VKORG")
    private String vkorg;

    /**
     * 分销渠道
     */
    @JsonProperty("VTWEG")
    @Alias("VTWEG")
    private String vtweg;

    /**
     * 扣点
     */
    @JsonProperty("DISCOUNT")
    @Alias("DISCOUNT")
    private BigDecimal discount;

    /**
     * VAT号码
     */
    @JsonProperty("VATNUM")
    @Alias("VATNUM")
    private String vatnum;

    /**
     * 发票批号
     */
    @JsonProperty("ZNO2")
    @Alias("ZNO2")
    private String zno2;

    /**
     * 开具增值税发票日期
     */
    @JsonProperty("ZIVDATE")
    @Alias("ZIVDATE")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zivDate;

    /**
     * K605，Y605折扣单价
     */
    @JsonProperty("DISCOUNT_605")
    @Alias("DISCOUNT_605")
    private BigDecimal discount605;

    /**
     * 订单渠道
     */
    @JsonProperty("KONDA")
    @Alias("KONDA")
    private String konda;
}
