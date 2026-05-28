package cn.wilmar.acrc.factory;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory
 * @description: 各流程审批完成时操作
 * @author: guofeng5
 * @createAt: 2024-04-29 19:12
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 19:12
 * @comments: 各流程审批完成时操作
 * @version: V1.0
 */
public interface AcrcWorkflowOperator {
    /**
     * 单据审批完成时，各流程操作
     * @param: 业务单号
     * @return: boolean
     * @author: guof
     * @Date: 2024/3/24 15:08
     */
    boolean workflowComplete(String businessId);
}
