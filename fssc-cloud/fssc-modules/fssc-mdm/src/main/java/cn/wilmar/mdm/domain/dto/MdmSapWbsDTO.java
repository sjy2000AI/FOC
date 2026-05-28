package cn.wilmar.mdm.domain.dto;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.system.api.domain.MdmSapWbs;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;


@Data
public class MdmSapWbsDTO implements Serializable {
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

    @Alias("IT_WBS")
    @JsonProperty("IT_WBS")
    private List<MdmSapWbs> mdmSapWbsList;
}
