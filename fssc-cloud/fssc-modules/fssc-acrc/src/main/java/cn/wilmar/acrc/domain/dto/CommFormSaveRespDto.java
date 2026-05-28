package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 单据提交或保存时返回给前端的通用结构
 * @date 2025/3/20 15:12
 */
@ApiModel(value = "单据提交或保存时返回给前端的通用结构")
@Data
public class CommFormSaveRespDto implements Serializable {

    //serialVersionUUID
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    private List<Message> messages;

    @Data
    class Message {
        public static final String TYPE_INFO = "info";
        public static final String TYPE_WARNING = "warning";
        public static final String TYPE_ERROR = "error";

        @ApiModelProperty(value = "消息类型", notes = "info/warning/error")
        private String messageType;

        @ApiModelProperty(value = "消息内容")
        private String messageContent;
    }

}
