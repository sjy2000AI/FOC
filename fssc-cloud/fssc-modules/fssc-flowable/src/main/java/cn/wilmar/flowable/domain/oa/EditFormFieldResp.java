package cn.wilmar.flowable.domain.oa;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class EditFormFieldResp {
    /**
     * 成功success 失败error
     */
    private String status;

    /**
     * 返回消息
     */
    private String message;

    /**
     * 任务信息
     */
    private Data data;

    @NoArgsConstructor
    @lombok.Data
    public static class Data {
        private String tablename;
        private String status;
    }

}
