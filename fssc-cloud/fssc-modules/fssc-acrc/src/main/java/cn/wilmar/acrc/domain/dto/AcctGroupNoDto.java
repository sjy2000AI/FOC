package cn.wilmar.acrc.domain.dto;

import lombok.Data;

/**
 * @Description: 对账批次分组号类
 * @Author: xinpu
 * @Date: 2025-11-07 8:32
 * @Version: v1.0
 **/
@Data
public class AcctGroupNoDto {
    // 旧分组号
    private Integer oldGroupNo;
    // 新分组号
    private Integer newGroupNo;
    // 新匹配key
    private String mtchKey;
}