package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 取消匹配入参类
 * @Author: xinpu
 * @Date: 2024-01-16 16:30
 * @Version: v1.0
 **/
@ApiModel(value = "取消匹配入参类")
@Data
public class CancelMatchVo extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务单号", required = true)
    @NotBlank(message = "{businessId}{canNotEmpty}")
    private String businessId;

    @ApiModelProperty(value = "对账批次号")
    @Excel(name = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "待取消分组号清单", required = true)
    @NotEmpty(message = "{groupNoList}{canNotEmpty}")
    private List<Integer> groupNoList;
}
