package com.ruoyi.system.domain.vo.mdm;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MDG主数据基础项和关联关系通用对象
 * @date 2024/1/31 14:18
 */
@ApiModel(value = "MDG主数据基础项和关联关系通用对象")
@Data
public class EvaRelations implements Serializable {
    @Serial
    private static final long serialVersionUID = -6216923705093739236L;

    /**
     * 关联关系
     */
    @ApiModelProperty(value = "关联关系list", notes = "用于关联关系")
    private List<KeyPair> relationships;
    /**
     * 删除标记
     */
    @ApiModelProperty(value = "删除标记", notes = "X表示删除")
    private String delete;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private String modifytime;
    /**
     * 编码
     */
    @ApiModelProperty(value = "编码", notes = "用于基础项")
    private String key;
    /**
     * 描述
     */
    @ApiModelProperty(value = "描述", notes = "用于基础项")
    private String description;
    private String ext1;
    private String ext2;
    private String ext3;
    private String ext4;
}
