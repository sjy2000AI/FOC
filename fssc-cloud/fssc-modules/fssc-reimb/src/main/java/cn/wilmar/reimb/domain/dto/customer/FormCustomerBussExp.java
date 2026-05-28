package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户生意经历
 * @date 2025/4/27 15:30
 */
@ApiModel(value = "客户生意经历&资源配置")
@Data
public class FormCustomerBussExp implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String spart;
    private String vtextSpart;
    private String vkorg;
    private String vtextVkorg;
    private String vtweg;
    private String vtextVtweg;
    private String zywxsyjl;
    private String zywxms;
    private String zzckmj;
    @ApiModelProperty(value = "合作公司")
    private String zzhzgs;
    private String zzjcxx;
    //结束日期
    @ApiModelProperty(value = "结束合作日期")
    private Date zzjsrq;
    @ApiModelProperty(value = "经营产品")
    private String zzjycp;
    //开始日期
    @ApiModelProperty(value = "开始合作日期")
    private Date zzksrq;
    @ApiModelProperty(value = "年度平均营业额")
    private String zzndpjed;
    private String zznqrs;
    private String zzshcs;
    private String zzywrs;
    private String zzywzj;

    private String kunnr;
    private String name1;
    private String aufsd2;
    //合作年限
    @ApiModelProperty(value = "合作年限")
    private String hznx;
    //合作公司经验
    @ApiModelProperty(value = "合作经验")
    private String hzgsjy;
    //市场网点数(小店)
    @ApiModelProperty(value = "市场网点数(小店)")
    private String scwdsXd;
    //市场网点数(商超)
    @ApiModelProperty(value = "市场网点数(商超)")
    private String scwdsSc;
    //经销商传统渠道覆盖能力
    @ApiModelProperty(value = "经销商传统渠道覆盖能力")
    private String jxsfg70X;
    //经销商经营主要行业系统名称
    @ApiModelProperty(value = "经销商经营主要行业系统名称")
    private String jxsjyhyName;
    //投入我司业务资金淡季(万元)
    @ApiModelProperty(value = "投入我司业务资金淡季(万元)")
    private java.math.BigDecimal trywzjD;
    //投入我司业务资金旺季(万元)
    @ApiModelProperty(value = "投入我司业务资金旺季(万元)")
    private java.math.BigDecimal trywzjW;
    //关户原因
    @ApiModelProperty(value = "关户原因")
    private String accountCloseReason;
    //关户原因备注
    @ApiModelProperty(value = "关户原因备注")
    private String accountCloseRemarks;
}
