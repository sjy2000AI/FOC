package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Data
public class ValidationResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Set<String> invalidUsers = new HashSet<>();
    private Set<String> invalidReports = new HashSet<>();
    private Set<String> invalidBukrs = new HashSet<>();

    public boolean isValid() {
        return invalidUsers.isEmpty()
                && invalidReports.isEmpty()
                && invalidBukrs.isEmpty();
    }

    public String getMessage() {
        StringBuilder sb = new StringBuilder();
        if (!invalidUsers.isEmpty()) {
            sb.append("<br>").append("无效域账号：").append(invalidUsers).append("<br>");
        }
        if (!invalidReports.isEmpty()) {
            sb.append("无效报表ID：").append(invalidReports).append("<br>");
        }
        if (!invalidBukrs.isEmpty()) {
            sb.append("无效公司代码：").append(invalidBukrs);
        }
        return sb.toString();
    }
}