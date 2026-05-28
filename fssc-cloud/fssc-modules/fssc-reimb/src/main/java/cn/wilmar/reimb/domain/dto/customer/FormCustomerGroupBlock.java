package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户数据-集团层批量冻结解冻
 * @date 2025/4/27 14:29
 */
@ApiModel(value = "客户数据-集团层批量冻结解冻")
@Data
public class FormCustomerGroupBlock {
    private Long id;
    private String businessId;
    private String processId;
    private String bpHeader;
    private String kunnr;
    private String name;
    private String sperrD;
    private String sperrJ;
    private String aufsdD;
    private String aufsdDText;
    private String aufsdJ;
    private String zmdgblkReason;
    private String zmdgblkReasonDes;
    private String zzblkReasonNote;
}
