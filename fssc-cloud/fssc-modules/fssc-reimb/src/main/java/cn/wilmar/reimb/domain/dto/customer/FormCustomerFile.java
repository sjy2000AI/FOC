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
 * @description: 客户主数据审批附件信息
 * @date 2025/4/27 15:01
 */
@Data
@ApiModel(value = "客户主数据审批附件信息")
public class FormCustomerFile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String bpHeader;
    private String zbpFlid;
    private String zzflcat;
    //附件类型
    @ApiModelProperty(value = "附件类型")
    private String zflcatDes;
    private String zzflcont;
    @ApiModelProperty(value = "添加时间")
    private Date zzflctat;
    private String zzflctby;
    private String zzflinstt;
    private String zzflnum;
    private String zzflsize;
    //附件名称
    @ApiModelProperty(value = "附件名称")
    private String zzfltitle;
    private String zzfltype;
    private Date zzflvfrom;
    private Date zzflvto;
    //SharePoint附件地址
    @ApiModelProperty(value = "SharePoint附件地址", notes = "不是完整地址，需要调用后端接口打开附件")
    private String zzspflid;
}
