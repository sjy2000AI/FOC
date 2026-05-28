package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.fssc2.Fssc2ApproveConditionVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2ApproveResponseVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2CounterSignUserVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2EmpFilter;
import cn.wilmar.flowable.domain.fssc2.Fssc2ProcHistoryFilterVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2RoleEmplVO;
import cn.wilmar.flowable.domain.fssc2.Fssc2TaskInstanceVO;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.domain.vo.FlowTodoVo;
import cn.wilmar.flowable.domain.vo.MobileFilterVo;

import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version V1.0
 * @Project fssc-cloud
 * @Package cn.wilmar.flowable.service
 * @InterfaceName IFssc2Service
 * @description FSSC2相关接口
 * @date 2024年8月14日 09:04
 */
public interface IFssc2Service {

    List<FlowTodoVo> getTodoList(String adAccount, FlowQueryVo queryVo);

    List<FlowFinishDto> getFinishedList(MobileFilterVo mobileFilterVo);

    Map<String, Integer> getTodoCount(java.lang.String adAccount);

    /**
     * @MethodName: getTaskInstanceList
     * @Description: 查询2.0 流程审批记录
     * @Author: yangmingrui
     * @Date: 2025/4/27 15:43
     * @param: filter 查询条件
     * @return: java.util.List<cn.wilmar.flowable.domain.fssc2.Fssc2TaskInstanceVO>
     */
    List<Fssc2TaskInstanceVO> getTaskInstanceList(Fssc2ProcHistoryFilterVO filter);

    /**
     * @MethodName: queryCountersignList
     * @Description: 查询加签人员列表
     * @Author: yangmingrui
     * @Date: 2025/4/27 15:43
     * @param: filter 查询条件
     * @return: java.util.List<cn.wilmar.flowable.domain.fssc2.Fssc2RoleEmplVO>
     */
    List<Fssc2RoleEmplVO> queryCountersignList(Fssc2EmpFilter filter);

    /**
     * @MethodName: queryMbCountersignList
     * @Description: 查询2.0移动端加签人员列表
     * @Author: yangmingrui
     * @Date: 2025/5/7 20:40
     * @param: filter
     * @return: java.util.List<cn.wilmar.flowable.domain.fssc2.Fssc2CounterSignUserVO>
     */
    List<Fssc2CounterSignUserVO> queryMbCountersignList(Fssc2EmpFilter filter);

    /**
     * @MethodName: fssc2WxApprove
     * @Description: 2.0移动审批接口
     * @Author: yangmingrui
     * @Date: 2025/4/28 14:33
     * @param: approveConditionVO
     * @return: java.lang.String
     */
    Fssc2ApproveResponseVO fssc2WxApprove(Fssc2ApproveConditionVO approveConditionVO);
}
