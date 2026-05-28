package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FlowCfgApprovePriority;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【flow_cfg_approve_priority(流程优先审批设置)】的数据库操作Service
* @createDate 2024-08-28 17:35:02
*/
public interface IFlowCfgApprovePriorityService extends IService<FlowCfgApprovePriority> {

    /**
     * @MethodName: queryByUser
     * @Description: 根据用户查询流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 21:21
     * @param: userName 域账号
     * @return: java.util.List<cn.wilmar.flowable.domain.FlowCfgApprovePriority>
     */
    List<FlowCfgApprovePriority> queryByUser(String userName);

    /**
     * @MethodName: deleteByUser
     * @Description: 删除指定用户流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 21:39
     * @param: userName 域账号
     * @return: boolean
     */
    boolean deleteByUser(String userName);

}
