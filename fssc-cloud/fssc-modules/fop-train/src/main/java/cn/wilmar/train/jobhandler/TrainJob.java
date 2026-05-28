package cn.wilmar.train.jobhandler;


import cn.wilmar.train.controller.*;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TrainJob {

    @Autowired
    private TrainChecktimeController trainChecktimeController;

    @Autowired
    private TrainUserinfoController trainUserinfoController;

    @Autowired
    private MaycurFetchController maycurFetchController;

    @Autowired
    private EmLeaveController emLeaveController;

    @Autowired
    private EmOvertimeController emOvertimeController;

    @Autowired
    private TrainEmNonTimeController trainEmNonTimeController;

    @Autowired
    private EmNonShanghaiController emNonShanghaiController;
    /**
     * 打卡时间 定时任务
     */
    @XxlJob("trainJob")
    public void TrainJob() throws Exception {
        trainChecktimeController.getData();
        log.info("### commitEpmJob is invoked");
    }

    /**
     * 用户获取 定时任务
     */
    @XxlJob("userinfoJob")
    public void UserinfoJob() throws Exception{
        trainUserinfoController.getData3();
        log.info("### commitEpmJob is invoked");
    }

    /**
     * 每刻飞机票 定时任务
     */
    @XxlJob("maycurOrderFlightTimeJob")
    public void maycurOrderFlightTimeJob() throws Exception{
        maycurFetchController.maycurOrderFlightTime();
        log.info("### commitEpmJob is invoked");
    }

    /**
     * 每刻打车 定时任务
     */
    @XxlJob("maycurOrderCarTimeJob")
    public void maycurOrderCarTimeJob() throws Exception{
        maycurFetchController.maycurOrderCarTime();
        log.info("### commitEpmJob is invoked");
    }

    @XxlJob("leaveJob")
    public void leaveJob() throws Exception {
        emLeaveController.getDataLeave();
        log.info("### leaveJob is invoked");
    }

    @XxlJob("overtimeJob")
    public void overtimeJob() throws Exception {
        emOvertimeController.getDataOver();
        log.info("### overtimeJob is invoked");
    }

    @XxlJob("nontimeJob")
    public void nontimeJob() throws Exception {
        trainEmNonTimeController.getDataNon();
        log.info("### nontimeJob is invoked");
    }

    @XxlJob("shanghaiJob")
    public void shanghaiJob() throws Exception {
        emNonShanghaiController.getDataShanghai();
        log.info("### shanghaiJob is invoked");
    }
}
