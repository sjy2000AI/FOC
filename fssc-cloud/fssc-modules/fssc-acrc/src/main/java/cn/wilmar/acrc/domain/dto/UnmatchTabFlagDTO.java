package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: UnmatchTabFlagDTO
 * @Description: 无法匹配跟进流程页签标识
 * @Author: yangmingrui
 * @CreateAt: 2025-03-17 10:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-17 10:49
 * @Comments: 无法匹配跟进流程页签标识
 * @version: V1.0
 */
@ApiModel(value = "UnmatchTabFlagDTO", description = "无法匹配跟进流程页签标识类")
@Data
public class UnmatchTabFlagDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 是否存在待确认
     */
    private boolean existUnconfirmed;

    /**
     * 是否存在未开票
     */
    private boolean existUninvoiced;

    /**
     * 是否存在已取消
     */
    private boolean existCanceled;

    /**
     * 是否存在已匹配
     */
    private boolean existMatched;
}
