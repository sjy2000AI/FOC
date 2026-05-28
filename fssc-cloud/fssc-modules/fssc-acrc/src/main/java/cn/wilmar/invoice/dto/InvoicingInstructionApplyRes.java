package cn.wilmar.invoice.dto;

import lombok.Data;

/**
 * 开票指令申请响应类
 */
@Data
public class InvoicingInstructionApplyRes {

    /**
     * 指令编号
     * 当请求时没有传入 batchNo，则会返回
     */
    private String instructionNo;

    /**
     * 任务 ID
     * 当请求时没有传入 taskId，则会返回
     */
    private String taskId;

}
