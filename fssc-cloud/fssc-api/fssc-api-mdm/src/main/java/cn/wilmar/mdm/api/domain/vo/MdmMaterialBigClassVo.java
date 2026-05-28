package cn.wilmar.mdm.api.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description: 物料大类Vo
 * @Author: xinpu
 * @Date: 2026-03-12 9:20
 * @Version: v1.0
 **/
@Data
public class MdmMaterialBigClassVo {
    @ApiModelProperty("物料大类编号")
    private String code;
    
    @ApiModelProperty("物料大类描述")
    private String name;
    
    List<CodeNameVo> midClassList;
}