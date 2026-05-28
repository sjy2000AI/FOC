package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.domain
 * @ClassName: Fssc2ReturnMessage
 * @Description: 返回消息
 * @Author: yangmingrui
 * @CreateAt: 2024-03-28 13:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-28 13:49
 * @Comments: 返回消息
 * @version: V1.0
 */
@Data
@ApiModel(value = "返回结果", description = "专属结构")
public class Fssc2ReturnMessage implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String result;

    private String resultTxt;

    private String processId;

    private String businessId;
}
