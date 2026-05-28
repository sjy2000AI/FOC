package cn.wilmar.diff.domain;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.domain
 * @ClassName: ReturnMessage
 * @Description: 返回消息
 * @Author: yangmingrui
 * @CreateAt: 2024-03-28 13:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-28 13:49
 * @Comments: 返回消息
 * @version: V1.0
 */
@Data
public class ReturnMessage implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiParam(value = "返回类型")
    @Alias("EM_TYPE")
    private String emType;
    @ApiParam(value = "返回消息")
    @Alias("EM_MSG")
    private String emMsg;
}
