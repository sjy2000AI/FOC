package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: SseUnMatchResponseDTO
 * @Description: 量差流程刷新匹配SSE返回结果类
 * @Author: yangmingrui
 * @CreateAt: 2025-03-11 13:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-11 13:56
 * @Comments: 量差流程刷新匹配SSE返回结果类
 * @version: V1.0
 */
@Data
public class SseUnMatchResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Integer progress;
    private String msg;
    private boolean procComplete;

    public SseUnMatchResponseDTO(Integer progress, String msg, boolean procComplete) {
        this.progress = progress;
        this.msg = msg;
        this.procComplete = procComplete;
    }
}
