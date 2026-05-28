package cn.wilmar.mdm.domain.dto;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 同过MULE调用SAP成本中心接口的返回对象
 * @date 2025/9/2 10:52
 */
@Data
public class CostCenterDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 返回消息类型 S：成功
     */
    @Alias("EM_TYPE")
    @JsonProperty("EM_TYPE")
    private String type;

    /**
     * 返回消息
     */
    @Alias("EM_MSG")
    @JsonProperty("EM_MSG")
    private String message;

    @Alias("IT_COST")
    @JsonProperty("IT_COST")
    private List<CostCenterDetail> costCenterDetails;
}
