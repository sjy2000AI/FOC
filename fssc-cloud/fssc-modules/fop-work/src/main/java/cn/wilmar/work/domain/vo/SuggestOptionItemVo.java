package cn.wilmar.work.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 改善建议下拉项（兼容原字典结构 value / label）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuggestOptionItemVo {
    private String value;
    private String label;
}
