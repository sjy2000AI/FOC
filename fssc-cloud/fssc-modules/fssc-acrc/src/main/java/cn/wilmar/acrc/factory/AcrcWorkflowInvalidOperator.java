package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.api.domain.CommCcpHead;

/**
 * @Description: 流程作废后的操作
 * @Author: xinpu
 * @Date: 2024-10-25 10:25
 * @Version: v1.0
 **/
public interface AcrcWorkflowInvalidOperator {
    boolean workflowInvalid(CommCcpHead head);
}