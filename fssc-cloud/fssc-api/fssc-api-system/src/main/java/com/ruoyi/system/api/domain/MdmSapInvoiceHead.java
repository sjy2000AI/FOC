package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.constant.CommonConstants;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 订单(系统)发票抬头ZSGSD020
 * @TableName mdm_sap_invoice_head
 */
@TableName(value ="mdm_sap_invoice_head")
@Data
@Accessors(chain = true)
public class MdmSapInvoiceHead implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 开票凭证
     */
    private String vbeln;

    /**
     * 开票类型
     */
    private String fkart;

    /**
     * sd凭证类别
     */
    private String vbtyp;

    /**
     * 销售和分销凭证货币
     */
    private String waerk;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 名称
     */
    @JsonProperty("vkorg_txt")
    @Alias("vkorg_txt")
    private String vkorgTxt;

    /**
     * 分销渠道
     */
    private String vtweg;

    /**
     * 名称
     */
    @JsonProperty("vtweg_txt")
    @Alias("vtweg_txt")
    private String vtwegTxt;

    /**
     * 产品组
     */
    private String spart;

    /**
     * 名称
     */
    @JsonProperty("spart_txt")
    @Alias("spart_txt")
    private String spartTxt;

    /**
     * 出具发票索引和打印的出具发票日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fkdat;

    /**
     * 创建对象的人员名称
     */
    private String ernam;

    /**
     * 记录建立日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date erdat;

    /**
     * 输入时间
     */
    private String erzet;

    /**
     * 售达方
     */
    private String kunag;

    /**
     * 名称 1
     */
    @JsonProperty("kunag_txt")
    @Alias("kunag_txt")
    private String kunagTxt;

    /**
     * 参考凭证号
     */
    private String xblnr;

    /**
     * 分配编号
     */
    private String zuonr;

    /**
     * 已取消的出具发票凭证编号
     */
    private String sfakn;

    /**
     * 开票信息来源
     */
    private String bsource;

    /**
     * 客户清账属性
     */
    private String zkhsx;

    /**
     * 出具发票凭证被取消
     */
    private String fksto;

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

    @TableField(exist = false)
    private List<MdmSapInvoiceItem> invoiceItems;

    // 自定义setter方法处理null值
    public MdmSapInvoiceHead setSfakn(String sfakn) {
        this.sfakn = StrUtil.isEmpty(sfakn) ? CommonConstants.NORMAL_INVOICE_XBLNR : sfakn;
        // 如果使用了@Accessors(chain = true)，则返回this以支持链式调用
        return this;
    }
}