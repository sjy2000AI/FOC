package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: GenAcctKeyParamVO
 * @Description: 生成对账key参数VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-09 15:39
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-09 15:39
 * @Comments: 生成对账key参数VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "生成对账key参数VO", description = "生成对账key参数VO")
public class GenAcctKeyParamVO {

    @ApiModelProperty(value = "对账规则")
    private String acctRule;

    @ApiModelProperty(value = "数据对象")
    private Object obj;

    @ApiModelProperty(value = "数据类型")
    private String dataType;

    @ApiModelProperty(value = "行项目子流程信息")
    private Map<String, String> itemMap;

    @ApiModelProperty(value = "物料映射分组信息")
    private Map<String, Integer> mrtlMap;

    @ApiModelProperty(value = "是否只按对账规则生成对账匹配关键字")
    private boolean onlyByRule;

}
