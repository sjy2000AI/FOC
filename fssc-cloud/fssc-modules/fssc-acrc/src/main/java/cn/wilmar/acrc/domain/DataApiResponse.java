package cn.wilmar.acrc.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 数据平台接口返回数据模型
 * @date 2025/6/24 11:11
 */
@Data
public class DataApiResponse<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "总数")
    private long total;

    @ApiModelProperty(value = "当前页码")
    private long pageNo;

    @ApiModelProperty(value = "每页数量")
    private long pageSize;

    private List<T> data;
}
