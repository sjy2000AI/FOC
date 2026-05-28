package cn.wilmar.work.domain.dto;

import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import lombok.Data;

/**
 * 智能审核校验点-我的已办
 */
@Data
public class CheckpointTurnoverDTO extends DocumentAuditResultExpenselineCheckpoint {
    // 是否经过一审
    private Boolean isTurnover1;
    // 是否经过二审
    private Boolean isTurnover2;
    // 是否经过退单
    private Boolean isTurnover3;

    // 是否通过
    private Long isPass1;
    private Long isPass2;
    private Long isPass3;

    // 过单意见
    private String passComm1;
    private String passComm2;
    private String passComm3;

    // 退单大类
    private String backBigType1;
    private String backBigType2;
    private String backBigType3;

    // 退单小类
    private String backSmallType1;
    private String backSmallType2;
    private String backSmallType3;

    // 退单意见
    private String backComm1;
    private String backComm2;
    private String backComm3;

    // 业务规范意见
    private String busStanComm1;
    private String busStanComm2;
    private String busStanComm3;
}
