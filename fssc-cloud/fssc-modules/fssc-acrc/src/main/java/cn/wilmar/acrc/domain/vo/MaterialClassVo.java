package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 物料类别Vo
 * @Author: xinpu
 * @Date: 2026-03-07 9:30
 * @Version: v1.0
 **/
@Data
public class MaterialClassVo {
    @ApiModelProperty("物料大类")
    private String bigClass;
    
    @ApiModelProperty("物料大类描述")
    private String bigClassTxt;

    @ApiModelProperty("物料中类")
    private String midClass;
    
    @ApiModelProperty("物料中类描述")
    private String midClassTxt;
    
    @ApiModelProperty("物料小类")
    private String smallClass;
    
    @ApiModelProperty("物料小类描述")
    private String smallClassTxt;
    
    @ApiModelProperty("物料小小类")
    private String subSmallClass;
    
    @ApiModelProperty("物料小小类描述")
    private String subSmallClassTxt;
}