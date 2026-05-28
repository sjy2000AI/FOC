package cn.wilmar.flowable.domain.oa;

import lombok.Data;

import java.util.List;

@Data
public class WorkflowTodoResp {
    //返回状态
    private String status;
    //返回信息
    private String message;
    //待办总条数
    private String total;
    //数据
    private List<WorkflowTodo> result;

}
