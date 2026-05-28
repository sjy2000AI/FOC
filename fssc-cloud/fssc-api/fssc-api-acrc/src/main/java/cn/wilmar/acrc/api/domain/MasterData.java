package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: MasterData
 * @Description: 字典码数据返回 Key value
 * @Author: guofeng5
 * @CreateAt: 2023-12-28 13:08
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-28 13:08
 * @Comments: 字典码数据行项目封装
 * @version: V1.0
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
     * @param: value
     * @param: label
     */
    public MasterData(String value, String label){
        this.setLabel(label);
        this.setValue(value);
    }
}