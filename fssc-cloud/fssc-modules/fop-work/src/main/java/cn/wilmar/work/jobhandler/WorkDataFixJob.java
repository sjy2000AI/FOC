package cn.wilmar.work.jobhandler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.EpmpendingTurnover;
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import cn.wilmar.work.service.impl.EpmpendingServiceImpl;
import cn.wilmar.work.service.impl.EpmpendingTurnoverServiceImpl;
import cn.wilmar.work.service.impl.ExcptionTurnoverNodeServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteFopLogService;
import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.vo.StartTimeOperLogVO;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


/**
 * @author kongjie
 * @version 1.0
 * @description: 基于场景的异常数据修复操作
 */

@Component
@Slf4j
public class WorkDataFixJob {

    @Autowired
    private ExcptionTurnoverNodeServiceImpl excptionTurnoverNodeService;

    @Autowired
    private RemoteFopLogService remoteFopLogService;

    @Autowired
    private EpmpendingTurnoverServiceImpl epmpendingTurnoverService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;


    /**
     * 修复异常场景0：流转记录push_times为空
     * @throws Exception
     */
    @XxlJob("fixDataScene0")
    public void fixDataScene0() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景0(流转记录push_times为空)");
        int i = excptionTurnoverNodeService.fixExceptionScene0();
        log.info("影响行数："+i);
        log.info("### 定时任务[结束]：修复异常场景0(流转记录push_times为空)");
    }

    /**
     * 修复异常场景1：同一节点记录有多个
     * @throws Exception
     */
    @XxlJob("fixDataScene1")
    public void fixDataScene1() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景1(同一节点记录有多个)");

        log.info("### 定时任务[结束]：修复异常场景1(同一节点记录有多个)");
    }

    /**
     * 修复异常场景2：打开时间 小于等于 任务创建时间
     * @throws Exception
     */
    @XxlJob("fixDataScene2")
    public void fixDataScene2() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景2(打开时间小于等于任务创建时间)");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 1.捞出所有打开时间小于等于任务创建时间的单子
        Date startDate = sdf.parse("2024-08-01 00:00:00");
        Date endDate = sdf.parse("2024-08-31 23:59:59");
        List<ExcptionTurnoverNode> exceptionList = excptionTurnoverNodeService.innerFetchExceptionScene2(startDate, endDate);
        log.info("影响行数："+exceptionList.size());
        for (ExcptionTurnoverNode item : exceptionList) {
            // 2.从操作日志中捞出（title='单据打开时间'、 操作人=审批人的user_name、 操作参数='\"HL2408C01000023M\" 0'）
            String userCode = item.getApprover();
            String operParam = String.format("\"%s\" %s", item.getDocumentNumber(), item.getPushTimes());
            StartTimeOperLogVO startTimeOperLogVO = new StartTimeOperLogVO();
            startTimeOperLogVO.setUserCode(userCode);
            startTimeOperLogVO.setOperParam(operParam);
            R<List<SysOperLog>> r = remoteFopLogService.getStartTimeOperLog(startTimeOperLogVO, SecurityConstants.INNER);
            if (r != null && r.getData() != null){
                List<SysOperLog> operLogList = r.getData();
                // 3.获取最早的操作日志，更新startTime
                if (CollUtil.isNotEmpty(operLogList)){
                    Date startTime = operLogList.getFirst().getOperTime();
                    LambdaUpdateWrapper<EpmpendingTurnover> epmpendingTurnoverLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingTurnoverLambdaUpdateWrapper.eq(EpmpendingTurnover::getDocumentNumber, item.getDocumentNumber())
                            .eq(EpmpendingTurnover::getPushTimes, item.getPushTimes())
                            .eq(EpmpendingTurnover::getBussNodeId, item.getBussNodeId())
                            .set(EpmpendingTurnover::getStartTime, startTime);
                    epmpendingTurnoverService.update(epmpendingTurnoverLambdaUpdateWrapper);
                }
            }
        }
        log.info("### 定时任务[结束]：修复异常场景2(打开时间小于等于任务创建时间)");
    }

    /**
     * 修复异常场景4：usercode不等于approver
     * @throws Exception
     */
    @XxlJob("fixDataScene4")
    public void fixDataScene4() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景4(usercode不等于approver)");
        excptionTurnoverNodeService.fixExceptionScene4();
        log.info("### 定时任务[结束]：修复异常场景4(usercode不等于approver)");
    }

    /**
     * 修复异常场景6：单据打开时间为空
     * @throws Exception
     */
    @XxlJob("fixDataScene6")
    public void fixDataScene6() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景6(单据打开时间为空)");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 1.捞出打开时间为空的单子
        Date startDate = sdf.parse("2024-08-01 00:00:00");
        Date endDate = sdf.parse("2024-08-31 23:59:59");
        List<ExcptionTurnoverNode> exceptionList = excptionTurnoverNodeService.innerFetchExceptionScene6(startDate, endDate);
        log.info("影响行数："+exceptionList.size());

        for (ExcptionTurnoverNode item : exceptionList) {
            // 2.从操作日志中捞出（title='单据打开时间'、 操作人=审批人的user_name、 操作参数='\"HL2408C01000023M\" 0'）
            String userCode = item.getApprover();
            String operParam = String.format("\"%s\" %s", item.getDocumentNumber(), item.getPushTimes());
            StartTimeOperLogVO startTimeOperLogVO = new StartTimeOperLogVO();
            startTimeOperLogVO.setUserCode(userCode);
            startTimeOperLogVO.setOperParam(operParam);
            R<List<SysOperLog>> r = remoteFopLogService.getStartTimeOperLog(startTimeOperLogVO, SecurityConstants.INNER);
            if (r != null && r.getData() != null){
                List<SysOperLog> operLogList = r.getData();
                // 3.获取最早的操作日志，更新startTime
                if (CollUtil.isNotEmpty(operLogList)){
                    Date startTime = operLogList.getFirst().getOperTime();
                    LambdaUpdateWrapper<EpmpendingTurnover> epmpendingTurnoverLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingTurnoverLambdaUpdateWrapper.eq(EpmpendingTurnover::getDocumentNumber, item.getDocumentNumber())
                            .eq(EpmpendingTurnover::getPushTimes, item.getPushTimes())
                            .eq(EpmpendingTurnover::getBussNodeId, item.getBussNodeId())
                            .set(EpmpendingTurnover::getStartTime, startTime);
                    epmpendingTurnoverService.update(epmpendingTurnoverLambdaUpdateWrapper);
                }
            }
        }
        log.info("### 定时任务[结束]：修复异常场景6(单据打开时间为空)");
    }

    /**
     * 修复异常场景9：同一单据 不同节点 打开时间相同
     * @throws Exception
     */
    @XxlJob("fixDataScene9")
    public void fixDataScene9() throws Exception {
        log.info("### 定时任务[开始]：修复异常场景9(同一单据 不同节点 打开时间相同)");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 1.捞出打开时间为空的单子
        Date startDate = sdf.parse("2024-08-01 00:00:00");
        Date endDate = sdf.parse("2024-08-31 23:59:59");
        List<ExcptionTurnoverNode> exceptionList = excptionTurnoverNodeService.innerFetchExceptionScene9(startDate, endDate);
        log.info("影响行数："+exceptionList.size());

        for (ExcptionTurnoverNode item : exceptionList) {
            // 2.从操作日志中捞出（title='单据打开时间'、 操作人=审批人的user_name、 操作参数='\"HL2408C01000023M\" 0'）
            String userCode = item.getApprover();
            String operParam = String.format("\"%s\" %s", item.getDocumentNumber(), item.getPushTimes());
            StartTimeOperLogVO startTimeOperLogVO = new StartTimeOperLogVO();
            startTimeOperLogVO.setUserCode(userCode);
            startTimeOperLogVO.setOperParam(operParam);
            R<List<SysOperLog>> r = remoteFopLogService.getStartTimeOperLog(startTimeOperLogVO, SecurityConstants.INNER);
            if (r != null && r.getData() != null){
                List<SysOperLog> operLogList = r.getData();
                // 3.获取最早的操作日志，更新startTime
                if (CollUtil.isNotEmpty(operLogList)){
                    Date startTime = operLogList.getFirst().getOperTime();
                    LambdaUpdateWrapper<EpmpendingTurnover> epmpendingTurnoverLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingTurnoverLambdaUpdateWrapper.eq(EpmpendingTurnover::getDocumentNumber, item.getDocumentNumber())
                            .eq(EpmpendingTurnover::getPushTimes, item.getPushTimes())
                            .eq(EpmpendingTurnover::getBussNodeId, item.getBussNodeId())
                            .set(EpmpendingTurnover::getStartTime, startTime);
                    epmpendingTurnoverService.update(epmpendingTurnoverLambdaUpdateWrapper);
                }
            }
        }
        log.info("### 定时任务[结束]：修复异常场景9(同一单据 不同节点 打开时间相同)");
    }

    /**
     * 修复epmpending表approve_time为空的数据
     */
    @XxlJob("fixApproveTimeEpmpending")
    public void fixApproveTimeEpmpending(){
        log.info("### fixApproveTimeEpmpending:找出epmpending表中approve_time为空的单子");
        // 找出epmpending表中approve_time为空的单子
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        epmpendingLambdaQueryWrapper.in(Epmpending::getBillFlag, new String[]{"8","9"})
                .isNull(Epmpending::getApproveTime);
        List<Epmpending> list = epmpendingService.list(epmpendingLambdaQueryWrapper);
        log.info("影响单据数量："+list.size());
        for (Epmpending epmpending : list) {
            // 查询turnover表中的最后一个审批节点
            LambdaQueryWrapper<EpmpendingTurnover> epmpendingTurnoverLambdaQueryWrapper = new LambdaQueryWrapper<>();
            epmpendingTurnoverLambdaQueryWrapper.eq(EpmpendingTurnover::getDocumentNumber, epmpending.getDocumentNumber())
                    .eq(EpmpendingTurnover::getPushTimes, epmpending.getPushTimes())
                    .in(EpmpendingTurnover::getBussNodeId, new String[]{"0","1","2","3"})
                    .last("order by approve_time desc limit 1");
            EpmpendingTurnover epmpendingTurnover = epmpendingTurnoverService.getOne(epmpendingTurnoverLambdaQueryWrapper);
            if (epmpendingTurnover != null && epmpendingTurnover.getApproveTime() != null && epmpending.getCreateTime().compareTo(epmpendingTurnover.getApproveTime()) < 0){
                epmpending.setApproveTime(epmpendingTurnover.getApproveTime());
                epmpending.setRemark("补approve_time");
            }
        }
        epmpendingService.updateBatchById(list);
    }
}
