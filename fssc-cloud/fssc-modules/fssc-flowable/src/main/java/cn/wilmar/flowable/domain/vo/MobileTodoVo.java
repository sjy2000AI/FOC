package cn.wilmar.flowable.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("移动端代办列表")
@Builder
public class MobileTodoVo {

    @ApiModelProperty("手机端列表")
    private List<FlowTodoVo> phoneTodos;

    @ApiModelProperty("电脑端列表")
    private List<FlowTodoVo> pcTodos;

}
