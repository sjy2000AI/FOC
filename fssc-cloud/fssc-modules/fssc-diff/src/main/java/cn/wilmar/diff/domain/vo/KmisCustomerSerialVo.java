package cn.wilmar.diff.domain.vo;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: kmis厂编主数据表
 * @Author: xinpu
 * @Date: 2024-01-24 9:48
 * @Version: v1.0
 **/
@ApiModel(value = "KmisCustomerSerialVo", description = "MULE传输KMIS厂编数据")
@Data
public class KmisCustomerSerialVo extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "KMIS传输流水号", required = true)
    private String batchId;

    @ApiModelProperty(value = "mule的trans_id")
    private String transId;

    @ApiModelProperty(value = "表头信息：同时可传输多个", required = true)
    private List<KmisCustomerSerialHeadVo> headers;

    @ApiModelProperty(value = "行项目信息：同时可传输多个", required = true)
    private List<KmisCustomerSerialItemVo> items;
}