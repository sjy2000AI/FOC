package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: StacPayDataForm
 * @Description: 赊销清账接收回款发票，回款账扣数据
 * @Author: guof
 * @CreateAt: 2024年1月31日19:28:31
 * @LastModifiedBy: guof
 * @LastModifiedAt: 2024年1月31日19:28:31
 * @Comments: 用于接收客户赊销清账接收回款发票，回款账扣数据
 * @version: V1.0
 */
@ApiModel(value = "StacPayDataForm", description = "赊销清账接收回款发票，回款账扣数据")
@Data
public class StacPayDataForm implements Serializable {
    @JsonProperty("IM_HKFP_CSPCH")
    @Alias("IM_HKFP_CSPCH")
    @ApiModelProperty(value = "回款发票-传输批次号", required = true, hidden = true)
    private String fpCspch;

    @JsonProperty("IM_HKFP_ZNUM")
    @Alias("IM_HKFP_ZNUM")
    @ApiModelProperty(value = "回款发票-数据数量", required = true, hidden = true)
    private Integer fpNum;

    @JsonProperty("IM_HKZK_CSPCH")
    @Alias("IM_HKZK_CSPCH")
    @ApiModelProperty(value = "回款账扣-传输批次号", required = true, hidden = true)
    private String zkCspch;

    @JsonProperty("IM_HKZK_ZNUM")
    @Alias("IM_HKZK_ZNUM")
    @ApiModelProperty(value = "回款账扣-数据数量", required = true, hidden = true)
    private Integer zkNum;

    @JsonProperty("TRANS_ID")
    @Alias("TRANS_ID")
    @ApiModelProperty(value = "transId", notes = "每次传输数据唯一标识")
    private String transId;// ESB 唯一标识

    @JsonProperty("SOURCE_SYS_ID")
    @Alias("SOURCE_SYS_ID")
    @ApiModelProperty(value = "源系统", notes = "来源系统缩写")
    private String sourceSysId;

    @JsonProperty("CREATETIME")
    @Alias("CREATETIME")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间", required = true)
    private Timestamp createTime;

    @JsonProperty("IT_HKZK")
    @Alias("IT_HKZK")
    @ApiModelProperty(value = "回款账扣信息")
    private List<StacFormAcctDiscount> zkList;

    @JsonProperty("IT_HKFP")
    @Alias("IT_HKFP")
    @ApiModelProperty(value = "回款发票信息")
    private List<StacFormHkInvoice> fpList;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}