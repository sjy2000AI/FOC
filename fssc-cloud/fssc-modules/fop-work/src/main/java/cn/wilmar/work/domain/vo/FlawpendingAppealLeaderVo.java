package cn.wilmar.work.domain.vo;

import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class FlawpendingAppealLeaderVo {
    /** 流程编号 */
    @Excel(name = "瑕疵单据号")
    private String processNumber;

    /** 退单原因 */
    @Excel(name = "退单原因/问题描述")
    private String backComm;

    /** 是否为质量事故 */
    @Excel(name = "质量事故")
    private String isQualityAccident;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 费用小类 */
    @Excel(name = "费用(投入)小类")
    private String costClass;

    /** 瑕疵责任人 */
    @Excel(name = "瑕疵责任人")
    private String loopOwnerName;

    /** 退单岗 */
    @Excel(name = "退单岗")
    private String instanceRejectName;

    /** 问题描述 */
    private String issueDesc;

    /** 审批时间 */
    @Excel(name = "发生日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;
}
