package cn.wilmar.work.factory;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.foc.factory
 * @description: 各流程审批完成时操作
 * @author: shijunyi
 * @comments: 各流程审批完成时操作
 */
public interface FocWorkflowOperator {
    /**
     * 单据审批完成时，各流程操作
     * @param: 业务单号
     * @return: boolean
     * @author: sjy
     */
    boolean workflowComplete(String flowInstanceId, String actionDomainAccount );
}
