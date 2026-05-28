package cn.wilmar.work.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DispatchVo {
    private String userCode;
    private String companyCode;
    private String peocessTypeDesc;
    private String documentTypeDesc;
    private String costTypeDesc;
    private String businessTypeDesc;
    private String documentNumber;
    private String startDate;
    private String endDate;
}
