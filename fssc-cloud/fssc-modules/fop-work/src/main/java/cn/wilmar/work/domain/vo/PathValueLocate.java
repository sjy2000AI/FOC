package cn.wilmar.work.domain.vo;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/3/11 13:40
 */
@Data
public class PathValueLocate {
    // 区分值
    private Integer times;

    // 键
    private String field;

    // 值
    private String value;

    public PathValueLocate() {
    }

    public PathValueLocate(Integer times, String field, String value) {
        this.times = times;
        this.field = field;
        this.value = value;
    }
}
