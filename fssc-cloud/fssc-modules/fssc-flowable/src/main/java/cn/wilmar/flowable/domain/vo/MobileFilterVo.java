package cn.wilmar.flowable.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

/**
 * <p>移动审批--请求参数<p>
 *
 * @author zhouming
 * @date 2024年9月26日 15:56
 */
@Data
@ApiModel("移动审批查询相关--请求参数")
public class MobileFilterVo {

    @ApiModelProperty("用于前端搜索")
    private String searchValue;

    @ApiModelProperty("任务完成人|审批人")
    private String taskCompleteBy;

    @ApiModelProperty("单据分类")
    private List<String> formCategory;

    @ApiModelProperty("当前页码")
    private String pageNum;

    @ApiModelProperty("每页条数")
    private String pageSize;

    @ApiModelProperty("流程类型")
    private String procType;

    @ApiModelProperty("流程类型描述")
    private String procTypeName;

    @ApiModelProperty("流程申请开始时间")
    private Timestamp createDateFrom;

    @ApiModelProperty("流程申请结束时间")
    private Timestamp createDateTo;

}
