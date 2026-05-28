package cn.wilmar.flowable.domain.oa;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class CurrentApproverResp {
    private List<CurrentUser> currentUser;
    private String currentNodeId;
    private String currentNode;
    private String currentNodeType;
    //0 非会签，1 会签
    private String currentGroupType;
    //最后操作时间
    private String lastOperateDate;
    private String status;
    private String message;

    @NoArgsConstructor
    @Data
    public static class CurrentUser {
        private String ad;
        private String name;
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param status 状态
     * @param message 返回内容
     */
    public CurrentApproverResp(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public static CurrentApproverResp error()
    {
        //状态，1：成功，2：失败
        return new CurrentApproverResp("2", null);
    }

    /**
     * 是否为成功; 状态，1：成功，2：失败
     * @return 结果
     */
    public boolean isSuccess()
    {
        return "1".equals(status);
    }

}
