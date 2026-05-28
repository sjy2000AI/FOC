package com.wilmar.common.esign.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class OrganizationResp {
    private String message;
    private List<ESignOrganizeInfo> organize;
    private Boolean success;
    private Integer total;

}
