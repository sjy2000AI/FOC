package cn.wilmar.acrc.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 数据平台营销毛利表VO
 * @date 2025/6/23 11:14
 */
@Data
public class AcrcMarketGrossProfitVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    //当前页码
    @JsonIgnore
    private Integer pageNo;

    //每页数量
    @JsonIgnore
    private Integer pageSize;

    //当前用户
    @JsonIgnore
    private String ad;

    //是否显示总数
    @JsonIgnore
    private boolean showTotal;
    /**
     * 年月
     */
    @ApiModelProperty("年月")
    @NotBlank(message = "年月不能为空")
    private String yearMonth;

    /**
     * 事业部代码
     */
    @ApiModelProperty("事业部代码")
    private String businessCode;

    /**
     * 客户代码
     */
    @ApiModelProperty("客户代码")
    private String customerCode;
    /**
     * 物料代码
     */
    @ApiModelProperty("物料代码")
    private List<String> materialCode;
    /**
     * 物料描述
     */
    @ApiModelProperty("物料描述")
    private String materialName;
    /**
     * 物料产线代码
     */
    @ApiModelProperty("物料产线代码")
    private List<String> productLineCode;
    /**
     * 物料产线描述
     */
    @ApiModelProperty("物料产线描述")
    private String productLineName;

    /**
     * 产线-项目组代码
     */
    @ApiModelProperty("产线-项目组代码")
    private List<String> projectTeamCode;
    /**
     * 产线-项目组描述
     */
    @ApiModelProperty("产线-项目组描述")
    private String projectTeamName;

    /**
     * 品牌代码
     */
    @ApiModelProperty("品牌代码")
    private List<String> brandCode;
}
