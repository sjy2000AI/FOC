package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain
 * @className: ReturnMsg
 * @description: 接收Mule的返回消息
 * @author: guofeng5
 * @createAt: 2024-02-26 14:33
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-26 14:33
 * @comments: 接收Mule的返回消息
 * @version: V1.0
 */
@Data
public class ReturnMsg implements Serializable {
    @ApiParam(value = "返回类型")
    @Alias("EM_TYPE")
    @JsonProperty("EM_TYPE")
    private String emType;
    @ApiParam(value = "返回消息")
    @Alias("EM_MSG")
    @JsonProperty("EM_MSG")
    private String emMsg;
    @Alias("EM_MESSAGE")
    @JsonProperty("EM_MESSAGE")
    private String emMessage;
    @Alias("IT_MAIN")
    @JsonProperty("IT_MAIN")
    private List<UnpaidParamVbeln> itMain;
    @Alias("ET_RETURN")
    @JsonProperty("ET_RETURN")
    private List<UnpaidResult> unpaidResults;

    @Serial
    private static final long serialVersionUID = 8618045341179251075L;
}