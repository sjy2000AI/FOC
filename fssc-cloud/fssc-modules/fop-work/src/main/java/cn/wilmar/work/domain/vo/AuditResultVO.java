package cn.wilmar.work.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * cvm审核结果报文VO
 * 新报文结构
 */
@Data
public class AuditResultVO {
    // 是否成功
    private Boolean successful;

    // S3规则结果地址
    private String data;

    // 单据号
    @JsonProperty("report_key")
    private String documentNumber;
}
