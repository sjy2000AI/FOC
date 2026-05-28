package cn.wilmar.system.domain;

import lombok.Data;

@Data
public class Layout {
    //字段的prop名
    private String prop;
    //字段的标签名
    private String label;
    //字段宽度
    private Integer width;
    //字段是否可见
    private Boolean visible;
}
