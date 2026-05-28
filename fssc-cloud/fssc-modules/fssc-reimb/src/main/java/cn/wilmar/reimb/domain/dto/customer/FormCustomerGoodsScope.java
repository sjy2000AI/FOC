package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 商品范围
 * @date 2025/4/27 17:31
 */
@Data
@ApiModel(value = "商品范围")
public class FormCustomerGoodsScope implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty(value = "单号")
    private String businessId;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "销售组织描述")
    private String vtextVkorg;
    @ApiModelProperty(value = "业务线编码")
    private String zywx;
    @ApiModelProperty(value = "业务线编码描述")
    private String zywxms;
    @ApiModelProperty(value = "物料产线编码")
    private String wlcxCode;
    @ApiModelProperty(value = "物料产线")
    private String wlcx;
    @ApiModelProperty(value = "品牌编码")
    private String brandCode;
    @ApiModelProperty(value = "品牌")
    private String brand;
    @ApiModelProperty(value = "品类编码")
    private String categoryCode;
    @ApiModelProperty(value = "品类")
    private String category;
    @ApiModelProperty(value = "品种编码")
    private String varietyCode;
    @ApiModelProperty(value = "品种")
    private String variety;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;
    @ApiModelProperty(value = "创建人")
    private String createBy;
    @ApiModelProperty(value = "创建人姓名")
    private String createByTxt;
    @ApiModelProperty(value = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyAt;
    @ApiModelProperty(value = "修改人")
    private String modifyBy;
    @ApiModelProperty(value = "修改人姓名")
    private String modifyByTxt;
}
