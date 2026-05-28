package cn.wilmar.flowable.domain.vo;

import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("移动端已办列表")
@Builder
public class MobileFinishVo {

    @ApiModelProperty("总记录数")
    private long allTotal;

    @ApiModelProperty("FSSC3总记录数")
    private long fssc3Total;

    @ApiModelProperty("FSSC2总记录数")
    private long fssc2Total;

    @ApiModelProperty("FSSC3已办列表")
    private List<FlowFinishDto> fssc3Finishes;

    @ApiModelProperty("FSSC2已办列表")
    private List<FlowFinishDto> fssc2Finishes;

}
