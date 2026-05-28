package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 准入评估信息
 * @date 2025/4/28 10:54
 */
@Data
@ApiModel(value = "准入评估")
public class FormCustomerEva {

    // ID
    @ApiModelProperty(value = "ID")
    private Long id;

    // 业务ID
    @ApiModelProperty(value = "业务ID")
    private String businessId;

    // 评估大类
    @ApiModelProperty(value = "评估大类", notes = "根据评估大类合并单元格")
    private String evaBigCategory;

    // 评估项
    @ApiModelProperty(value = "评估项")
    private String evaItem;

    // 评估标准
    @ApiModelProperty(value = "评估标准")
    private String evaStandard;

    // 评估分数
    @ApiModelProperty(value = "评估分数")
    private Integer evaScore;

    // 评估排序
    @ApiModelProperty(value = "评估排序")
    private String evaSort;

    // 客户代码
    @ApiModelProperty(value = "客户代码")
    private String customerCode;

    // 客户名称
    @ApiModelProperty(value = "客户名称")
    private String customerName;

    // 客户情况
    @ApiModelProperty(value = "客户情况")
    private String customerSituation;

    // 客户项结果
    @ApiModelProperty(value = "客户项结果")
    private String customerItemResult;

    // 客户项分数
    @ApiModelProperty(value = "客户项分数")
    private Integer customerItemScore;

    // 创建时间
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    // 创建人
    @ApiModelProperty(value = "创建人")
    private String createBy;

    // 创建人文本
    @ApiModelProperty(value = "创建人文本")
    private String createByTxt;

    // 修改时间
    @ApiModelProperty(value = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyAt;

    // 修改人
    @ApiModelProperty(value = "修改人")
    private String modifyBy;

    // 修改人文本
    @ApiModelProperty(value = "修改人文本")
    private String modifyByTxt;
}
