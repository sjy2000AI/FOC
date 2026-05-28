package cn.wilmar.mdm.api.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 编码-名称Vo 
 * @Author: xinpu
 * @Date: 2026-03-12 9:27
 * @Version: v1.0
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeNameVo {
    @ApiModelProperty("编码")
    private String code;
    
    @ApiModelProperty("名称")
    private String name;
}