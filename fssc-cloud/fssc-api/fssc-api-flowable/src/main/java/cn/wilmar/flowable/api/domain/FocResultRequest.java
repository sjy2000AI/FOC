package cn.wilmar.flowable.api.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 接收运营平台审核结果输入参数
 * @date 2024/4/11 16:39
 */
@Data
public class FocResultRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -5461016315608964138L;
    //单号  业务单号
    private String documentNumber;
    //审批轮次
    private Integer pushTimes;
    //来源
    private String source;
    //审核结果
    private String approveResult;
    //操作人
    private String operator;
    //操作动作
    private String action;
    //审批意见
    private String comments;
    //是否重走审批
    private String reAppr;
    //是否校验先预览凭证(智能审核通过不经过人工无需预览)
    private String isPreviewVoucher;
    //审批历史
    private List<FocTaskRecord> approvers;

    @Data
    public static class FocTaskRecord implements Serializable {

        @Serial
        private static final long serialVersionUID = 592404265538294173L;

        //创建时间
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date createdAt;
        //创建人、名称
        private String createdBy;
        private String createdByTxt;
        //完成时间
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date completedAt;
        //完成人、名称
        private String completedBy;
        private String completedTxt;
        //审批动作
        private String action;
        //审批结果
        private String approveResult;
        //审批意见
        private String approveComments;
        //任务类型
        private String taskType;
        //处理类型(C:领单，A:派单，T:转单)
        private String fsscType;
        //岗位
        private String postId;
        //扣分项
//        private List<CreditLog> creditLogs;
    }
}
