package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: ErrorInfo
 * @Description: 对账客户数据报错报错信息类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-27 10:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-27 10:01
 * @Comments: 给出具体uuid行项目的报错信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "客户对账数据返回结果—错误消息明细", description = "专属结构")
public class ErrorInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    //uuid
    @JsonProperty("uuid")
    @Alias("uuid")
    @ApiModelProperty(value = "报错行项目uuid", required = true, example = "")
    private String uuid;

    //具体报错消息
    @JsonProperty("info")
    @Alias("info")
    @ApiModelProperty(value = "报错行项目具体报错消息", required = true, example = "")
    private String info;

    //报错类型：IT_HKFP：回款发票；IT_HKZK：回款账扣；IT_DZSTJS：收退货结算单；IT_DZZRFY：折让费用
    @JsonProperty("dataType")
    @Alias("dataType")
    @ApiModelProperty(value = "报错行项目数据类型", required = true, example = "")
    private String dataType;

}
