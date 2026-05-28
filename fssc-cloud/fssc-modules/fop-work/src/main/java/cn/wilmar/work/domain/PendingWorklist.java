package cn.wilmar.work.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;
import java.util.List;

/**
 * 我的待办对象 pending_worklist
 *
 * @author shijunyi
 * @date 2023-11-28
 */
public class PendingWorklist extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    private Long id;

    /**
     * 待办编号
     */
    @Excel(name = "待办编号", needMerge = true,type = Excel.Type.EXPORT)
    private String pendingId;

    /**
     * 待办来源
     */
    @Excel(name = "待办来源", needMerge = true, readConverterExp = "0=年度工作复盘会,1=半年度工作复盘会,2=季度沟通会,3=管理月会,4=双周会,5=质量复盘会,6=系统复盘会,7=审计复盘会,8=标准复盘会,9=专项主题会,10=部门例会,11=小组例会,12=座谈会,13=转正答辩,14=参访交流,15=外部反馈,16=质量报告,17=3.0项目,18=管理层要求")
    private String source;

    /**
     * 待办分类
     */
    @Excel(name = "待办分类", needMerge = true, readConverterExp = "0=标准优化,1=系统优化,2=报表优化,3=智能研讨,4=业务分析,5=执行优化,6=流程穿刺")
    private String worktype;

    /**
     * 需求人
     */
    @Excel(name = "需求人", needMerge = true)
    private String demander;

    /**
     * 待办来源集合
     */
    private List sourceList;

    /**
     * 是否删除
     */
    private String isDeleted;

    /**
     * 待办事项
     */
    @Excel(name = "待办事项", needMerge = true)
    private String worklist;
    /**
     * 推进计划及进度
     */
    private String worklistPlan;

    /**
     * 待办分类集合
     */
    private List worktypeList;

    /**
     * 待办来源集合
     */
    private List typeList;

    /**
     * 待办内容
     */
    @Excel(name = "待办内容", needMerge = true)
    private String worklistDesc;

    /**
     * 策略及方案
     */
    @Excel(name = "策略及方案", needMerge = true,type = Excel.Type.EXPORT)
    private String strategy;

    /**
     * 级别
     */
    @Excel(name = "待办级别", needMerge = true, readConverterExp = "0=紧急重要,1=紧急不重要,2=重要不紧急,3=不紧急不重要")
    private String worklevel;

    /**
     * 待办工时
     */
    @Excel(name = "待办工时", needMerge = true,type = Excel.Type.EXPORT)
    private Double workHour;

    /**
     * 待办属性
     */
    @Excel(name = "待办属性", needMerge = true, readConverterExp = "0=公司级,1=部门级,2=集团级")
    private String attritube;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划开始时间", width = 30, dateFormat = "yyyy-MM-dd", needMerge = true,type = Excel.Type.EXPORT)
    private Date happenTime;

    /**
     * 首次计划开始时间
     */
    private Date firstPalnTime;

    /**
     * 计划完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划完成时间", width = 30, dateFormat = "yyyy-MM-dd", needMerge = true,type = Excel.Type.EXPORT)
    private Date planTime;

    /**
     * 计划完成时间开始和结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date planTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date planTimeEnd;

    /**
     * 更新时间开始和结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date updateTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date updateTimeEnd;

    /**
     * 待办状态
     */
    @Excel(name = "待办状态", needMerge = true, readConverterExp = "3=未开始,1=进行中,0=已完成,4=持续跟进,5=转项目,6=暂停,2=已取消",type = Excel.Type.EXPORT)
    private String state;


    /**
     * 待办状态集合
     */
//    @Excel(name = "待办状态集合",needMerge = true)
    private List stateList;


    /**
     * 完成进度
     */
    @Excel(name = "完成进度", needMerge = true,type = Excel.Type.EXPORT)
    private Integer schedule;

    /**
     * 责任人id
     */
    private Long userId;

    /**
     * 责任人
     */
    @Excel(name = "责任人", needMerge = true)
    private String userName;

    /**
     * 责任部门id
     */
    private Long deptId;

    /**
     * 待办来源集合
     */
    private List deptList;


    /**
     * 执行人
     */
    @Excel(name = "执行人", needMerge = true)
    private String executor;

    /**
     * 责任部门
     */
//    @Excel(name = "责任部门",needMerge = true)
    private String deptName;

    /**
     * 所属部门
     */
    @Excel(name = "责任部门", needMerge = true)
    private String myDept;

    /**
     * 实际开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实际开始时间", width = 30, dateFormat = "yyyy-MM-dd", needMerge = true,type = Excel.Type.EXPORT)
    private Date realStart;

    /**
     * 汇报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date reportTime;

    /**
     * 汇报开始和汇报结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date reportTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date reportTimeEnd;

    /**
     * 实际完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实际完成时间", width = 30, dateFormat = "yyyy-MM-dd", needMerge = true,type = Excel.Type.EXPORT)
    private Date realEnd;

    /**
     * 延期天数
     */
    @Excel(name = "延期天数", needMerge = true,type = Excel.Type.EXPORT)
    private int delayDays;


    /**
     * 结案结论
     */
    @Excel(name = "待办完结总结", needMerge = true,type = Excel.Type.EXPORT)
    private String conclusion;

    /**
     * 延期说明
     */
    private String statement;

    /**
     * 延期原因
     */
    @Excel(name = "延期原因", needMerge = true, type = Excel.Type.EXPORT)
    private String delayReason;

    /**
     * 文件保存连接
     */
    private String fileName;

    /**
     * 文件名
     */
    private String fileUrl;

    /**
     * 所属公司
     */
    private String myCompany;

    /**
     * 备注
     */
    private String remark;
    /**
     * 所属组别
     */
    private String myTeam;

    /**
     * 排序类
     */
    private String worklevelSort;
    private String scheduleSort;
    private String happenTimeSort;
    private String createTimeSort;
    private String updateTimeSort;

    /**
     * 推进计划子信息
     */
    @Excel(name = "推进计划",needMerge = true)
    private List<PendingPlan> pendingPlanList;

    /**
     *
     * 待办评分
     */
    private List<PendingRate> pendingRateList;

    /**
     *
     * 解决结果
     */
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMyCompany() {
        return myCompany;
    }


    public Double getWorkHour() {
        return workHour;
    }

    public void setWorkHour(Double workHour) {
        this.workHour = workHour;
    }

    public void setMyCompany(String myCompany) {
        this.myCompany = myCompany;
    }

    public String getMyDept() {
        return myDept;
    }

    public void setMyDept(String myDept) {
        this.myDept = myDept;
    }

    public String getMyTeam() {
        return myTeam;
    }

    public void setMyTeam(String myTeam) {
        this.myTeam = myTeam;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setPendingId(String pendingId) {
        this.pendingId = pendingId;
    }

    public String getPendingId() {
        return pendingId;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSource() {
        return source;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setHappenTime(Date happenTime) {
        this.happenTime = happenTime;
    }

    public Date getHappenTime() {
        return happenTime;
    }

    public void setFirstPalnTime(Date firstPalnTime) {
        this.firstPalnTime = firstPalnTime;
    }

    public Date getFirstPalnTime() {
        return firstPalnTime;
    }

    public void setPlanTime(Date planTime) {
        this.planTime = planTime;
    }

    public Date getPlanTime() {
        return planTime;
    }

    public void setWorklist(String worklist) {
        this.worklist = worklist;
    }

    public String getWorklist() {
        return worklist;
    }

    public void setWorklistPlan(String worklistPlan) {
        this.worklistPlan = worklistPlan;
    }

    public String getWorklistPlan() {
        return worklistPlan;
    }

    public void setWorktype(String worktype) {
        this.worktype = worktype;
    }

    public String getWorktype() {
        return worktype;
    }

    public void setWorklistDesc(String worklistDesc) {
        this.worklistDesc = worklistDesc;
    }

    public String getWorklistDesc() {
        return worklistDesc;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getState() {
        return state;
    }

    public Integer getSchedule() {
        return schedule;
    }

    public void setSchedule(Integer schedule) {
        this.schedule = schedule;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setExecutor(String executor) {
        this.executor = executor;
    }

    public String getExecutor() {
        return executor;
    }

    public void setDelayDays(int delayDays) {
        this.delayDays = delayDays;
    }

    public int getDelayDays() {
        return delayDays;
    }

    public void setWorklevel(String worklevel) {
        this.worklevel = worklevel;
    }

    public String getWorklevel() {
        return worklevel;
    }

    public void setAttritube(String attritube) {
        this.attritube = attritube;
    }

    public String getAttritube() {
        return attritube;
    }

    public void setDemander(String demander) {
        this.demander = demander;
    }

    public String getDemander() {
        return demander;
    }

    public void setRealStart(Date realStart) {
        this.realStart = realStart;
    }

    public Date getRealStart() {
        return realStart;
    }

    public void setRealEnd(Date realEnd) {
        this.realEnd = realEnd;
    }

    public Date getRealEnd() {
        return realEnd;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    public String getStrategy() {
        return strategy;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public String getStatement() {
        return statement;
    }

    public void setDelayReason(String delayReason) {
        this.delayReason = delayReason;
    }

    public String getDelayReason() {
        return delayReason;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public List<PendingPlan> getPendingPlanList() {
        return pendingPlanList;
    }

    public void setPendingPlanList(List<PendingPlan> pendingPlanList) {
        this.pendingPlanList = pendingPlanList;
    }

    public List<PendingRate> getPendingRateList() {
        return pendingRateList;
    }

    public void setPendingRateList(List<PendingRate> pendingRateList) {
        this.pendingRateList = pendingRateList;
    }

    public List getStateList() {
        return stateList;
    }

    public void setStateList(List stateList) {
        this.stateList = stateList;
    }

    public List getSourceList() {
        return sourceList;
    }

    public void setSourceList(List sourceList) {
        this.sourceList = sourceList;
    }

    public List getWorktypeList() {
        return worktypeList;
    }

    public void setWorktypeList(List worktypeList) {
        this.worktypeList = worktypeList;
    }

    public List getDeptList() {
        return deptList;
    }

    public void setDeptList(List deptList) {
        this.deptList = deptList;
    }


    public List getTypeList() {
        return typeList;
    }

    public void setTypeList(List typeList) {
        this.typeList = typeList;
    }

    public String getWorklevelSort() {
        return worklevelSort;
    }

    public void setWorklevelSort(String worklevelSort) {
        this.worklevelSort = worklevelSort;
    }

    public String getScheduleSort() {
        return scheduleSort;
    }

    public void setScheduleSort(String scheduleSort) {
        this.scheduleSort = scheduleSort;
    }

    public String getHappenTimeSort() {
        return happenTimeSort;
    }

    public void setHappenTimeSort(String happenTimeSort) {
        this.happenTimeSort = happenTimeSort;
    }

    public String getCreateTimeSort() {
        return createTimeSort;
    }

    public void setCreateTimeSort(String createTimeSort) {
        this.createTimeSort = createTimeSort;
    }

    public String getUpdateTimeSort() {
        return updateTimeSort;
    }

    public void setUpdateTimeSort(String updateTimeSort) {
        this.updateTimeSort = updateTimeSort;
    }

    @Override
    public String getRemark() {
        return remark;
    }

    @Override
    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getPlanTimeStart() {
        return planTimeStart;
    }

    public void setPlanTimeStart(Date planTimeStart) {
        this.planTimeStart = planTimeStart;
    }

    public Date getPlanTimeEnd() {
        return planTimeEnd;
    }

    public void setPlanTimeEnd(Date planTimeEnd) {
        this.planTimeEnd = planTimeEnd;
    }

    public Date getReportTime() {
        return reportTime;
    }

    public void setReportTime(Date reportTime) {
        this.reportTime = reportTime;
    }

    public Date getReportTimeStart() {
        return reportTimeStart;
    }

    public void setReportTimeStart(Date reportTimeStart) {
        this.reportTimeStart = reportTimeStart;
    }

    public Date getReportTimeEnd() {
        return reportTimeEnd;
    }

    public void setReportTimeEnd(Date reportTimeEnd) {
        this.reportTimeEnd = reportTimeEnd;
    }

    public Date getUpdateTimeStart() {
        return updateTimeStart;
    }

    public void setUpdateTimeStart(Date updateTimeStart) {
        this.updateTimeStart = updateTimeStart;
    }

    public Date getUpdateTimeEnd() {
        return updateTimeEnd;
    }

    public void setUpdateTimeEnd(Date updateTimeEnd) {
        this.updateTimeEnd = updateTimeEnd;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("pendingId", getPendingId())
                .append("source", getSource())
                .append("createTime", getCreateTime())
                .append("createBy", getCreateBy())
                .append("updateTime", getUpdateTime())
                .append("updateBy", getUpdateBy())
                .append("remark", getRemark())
                .append("isDeleted", getIsDeleted())
                .append("happenTime", getHappenTime())
                .append("firstPalnTime", getFirstPalnTime())
                .append("planTime", getPlanTime())
                .append("worklist", getWorklist())
                .append("worklistPlan", getWorklistPlan())
                .append("worktype", getWorktype())
                .append("worklistDesc", getWorklistDesc())
                .append("state", getState())
                .append("schedule", getSchedule())
                .append("userId", getUserId())
                .append("userName", getUserName())
                .append("deptId", getDeptId())
                .append("deptName", getDeptName())
                .append("executor", getExecutor())
                .append("delayDays", getDelayDays())
                .append("worklevel", getWorklevel())
                .append("attritube", getAttritube())
                .append("demander", getDemander())
                .append("realStart", getRealStart())
                .append("realEnd", getRealEnd())
                .append("strategy", getStrategy())
                .append("conclusion", getConclusion())
                .append("statement", getStatement())
                .append("delayReason", getDelayReason())
                .append("fileName", getFileName())
                .append("fileUrl", getFileUrl())
                .append("myCompany", getMyCompany())
                .append("myDept", getMyDept())
                .append("myTeam", getMyTeam())
                .append("workHour", getWorkHour())
                .append("pendingPlanList", getPendingPlanList())
                .append("pendingRateList", getPendingRateList())
                .append("reportTime", getReportTime())
                .append("status", getStatus())
                .toString();
    }
}
