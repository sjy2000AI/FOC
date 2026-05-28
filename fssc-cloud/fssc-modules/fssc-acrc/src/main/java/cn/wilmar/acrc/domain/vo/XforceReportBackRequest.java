package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceReportBackRequest
 * @Description: 云砺财务数据回告接口请求
 * @Author: yangmingrui
 * @CreateAt: 2024-08-22 13:26
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-22 13:26
 * @Comments: 云砺财务数据回告接口请求信息
 * @version: V1.0
 */
@ApiModel(value = "客户财务数据回告请求信息", description = "接收云砺财务数据后回告请求信息")
@Data
public class XforceReportBackRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "System_ID", notes = "每次传输数据唯一标识", required = true)
    @Alias("System_ID")
    @JsonProperty("System_ID")
    private String systemId;

    @ApiModelProperty(value = "Buss_Type", notes = "单据类型 收货单-01;退货单-02;结算单-03;付款单-04;费用-05", required = true)
    @Alias("Buss_Type")
    @JsonProperty("Buss_Type")
    private String bussType;

    @ApiModelProperty(value = "Suss_Flag", notes = "处理结果标记 S-成功,E-失败", required = true)
    @Alias("Suss_Flag")
    @JsonProperty("Suss_Flag")
    private String sussFlag;

    @ApiModelProperty(value = "Err_MSG", notes = "错误信息")
    @Alias("Err_MSG")
    @JsonProperty("Err_MSG")
    private String errMsg;
}
