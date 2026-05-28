package cn.wilmar.flowable.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 字典码封装成key-value的格式，value为值，label为描述
 * @date 2024/6/26 13:33
 */
@Data
@NoArgsConstructor
@ApiModel(value = "MasterData", description = "字典码封装成key-value的格式，value为值，label为描述")
public class MasterData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "字典码值")
    private String value;
    @ApiModelProperty(value = "字典码描述")
    private String label;

    /**
     * 按键-值，生成描述
     *
     * @param: value
     * @param: label
     */
    public MasterData(String value, String label) {
        this.setValue(value);
        this.setLabel(label);
    }
}
