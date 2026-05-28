package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacResultMsg
 * @description: 清账返回消息类
 * @author: guofeng5
 * @createAt: 2024-05-16 14:16
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-16 14:16
 * @comments: 清账返回消息类
 * @version: V1.0
 */
@Data
public class StacResultMsg implements Serializable {
    @ApiParam(value = "返回类型")
    private String emType;
    @ApiParam(value = "返回消息")
    private String emMsg;
    @ApiParam(value = "业务单号")
    private String businessId;
    @ApiParam(value = "应收明细数据")
    private List<StacFormPayDetail> payDetailList;
    @ApiParam(value = "RV单数据")
    private List<StacFormRvDetail> rvDetailList;
}