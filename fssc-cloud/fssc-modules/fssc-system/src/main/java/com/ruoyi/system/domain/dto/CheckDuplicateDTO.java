package com.ruoyi.system.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 检查公司代码重复DTO
 */
@Data
public class CheckDuplicateDTO {
    @NotBlank(message = "域账号不能为空")
    private String userName;

    @NotBlank(message = "报表ID不能为空")
    private String reportId;

    @NotEmpty(message = "公司代码列表不能为空")
    private List<String> bukrsList;
}