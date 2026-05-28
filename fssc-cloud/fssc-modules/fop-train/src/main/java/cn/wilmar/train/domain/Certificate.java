package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;
import java.util.List;

/**
 * 岗位资质对象 train_certificate
 *
 * @author kongjie
 * @date 2023-11-17
 */
@Data
public class Certificate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private String id;

    /** 用户名 */
    @Excel(name = "姓名",type = Excel.Type.IMPORT)
    private String userName;

    private Long userId;

    private Long deptId;

    @Getter
    @TableField(exist = false)
    private List deptList;
    /*用户部门等信息*/
    //姓名
    @Excel(name = "姓名",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String name;

    //员工id
    @Excel(name = "员工ID",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String userCode;

    //公司
    @Excel(name = "公司",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String company;

    //部门
    @Excel(name = "部门",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String department;

    //组别
    @Excel(name = "组别",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String team;

    //岗位
    @Excel(name = "岗位",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String post;

    /** 资质类型 */
    @Excel(name = "资质类型",readConverterExp = "1=岗位资质,2=职业证书")
    private String certificateType;

    /** 资质名称 */
    @Excel(name = "资质名称",readConverterExp = "1=单证管理岗,2=对账岗,4=非对账岗,5=费用审核岗-差旅,6=费用审核岗-日常,7=费用审核岗-营销A,8=费用审核岗-营销B,9=费用审核岗-运费&采购,10=内贸订单岗,12=外贸订单岗,13=支付岗,14=主数据审核岗")
    private String certificateName;

    private String sendDate;
    private String isSend;
    private String isEmailSend;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private Integer isDeleted;

    private String isPeopleDeleted;
    /** 资质级别 */
    @Excel(name = "资质级别",readConverterExp = "1=初级,2=中级,3=高级")
    private String certificateLevel;

    /** 岗位类型【1 主岗 0 兼岗】 */
    @Excel(name = "岗位类型",readConverterExp = "1=主岗,0=兼岗")
    private String postType;

    /** 考试日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "考试日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date examDate;
//    private String examDated;

    /** 理论成绩 */
    @Excel(name = "理论成绩")
    private Long theoryScore;

    /** 实操成绩 */
    @Excel(name = "实操成绩")
    private Long practiceScore;

    /** 考核综合成绩 */
    @Excel(name = "考核综合成绩")
    private Long totalScore;

    /** 有效开始 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "有效开始", width = 30, dateFormat = "yyyy-MM-dd",type = Excel.Type.IMPORT)
    private Date effectiveStart;

    /** 首次获得日期（同一姓名+资质名称下，is_passed=1 且 is_deleted=0 的最早 effective_start） */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "首次获得日期", width = 30, dateFormat = "yyyy-MM-dd", type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private Date firstEffectiveStart;
    @TableField(exist = false)
    private String effectiveStartd;
    /** 有效截至 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "有效截至", width = 30, dateFormat = "yyyy-MM-dd",type = Excel.Type.IMPORT)
    private Date effectiveEnd;
    @TableField(exist = false)
    private String effectiveEndd;
    /** 有效剩余天数【小于0显示 已过期】1 */
//    @Excel(name = "有效剩余天数【小于0 已过期 大于0 未过期】",type = Excel.Type.EXPORT)
    private Long effectiveLeft;

    @TableField(exist = false)
    private Long numStart;
    @TableField(exist = false)
    private Long numEnd;
    @TableField(exist = false)
    private String searchStr;


    /** 是否通过考试 */
    @Getter
    @Excel(name = "是否通过考试",readConverterExp = "1=是,0=否")
    private String isPassed;

    /** 是否继续认证 */
//    @Excel(name = "是否继续认证",readConverterExp = "0=是,1=否")
    private String isCertified;

    /**
     * 排序类
     */
    @TableField(exist = false)
    private String examDateSort;

    @TableField(exist = false)
    private String effectiveStartSort;

    @TableField(exist = false)
    private String effectiveEndSort;
    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }
    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getUserName()
    {
        return userName;
    }
    public void setCertificateType(String certificateType)
    {
        this.certificateType = certificateType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getCertificateType()
    {
        return certificateType;
    }
    public void setCertificateName(String certificateName)
    {
        this.certificateName = certificateName;
    }

    public String getCertificateName()
    {
        return certificateName;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setCertificateLevel(String certificateLevel)
    {
        this.certificateLevel = certificateLevel;
    }

    public String getCertificateLevel()
    {
        return certificateLevel;
    }
    public void setPostType(String postType)
    {
        this.postType = postType;
    }

    public String getPostType()
    {
        return postType;
    }
    public void setExamDate(Date examDate)
    {
        this.examDate = examDate;
    }

    public Date getExamDate()
    {
        return examDate;
    }
    public void setTheoryScore(Long theoryScore)
    {
        this.theoryScore = theoryScore;
    }

    public Long getTheoryScore()
    {
        return theoryScore;
    }
    public void setPracticeScore(Long practiceScore)
    {
        this.practiceScore = practiceScore;
    }

    public Long getPracticeScore()
    {
        return practiceScore;
    }
    public void setTotalScore(Long totalScore)
    {
        this.totalScore = totalScore;
    }

    public Long getTotalScore()
    {
        return totalScore;
    }
    public void setEffectiveStart(Date effectiveStart)
    {
        this.effectiveStart = effectiveStart;
    }

    public Date getEffectiveStart()
    {
        return effectiveStart;
    }
    public void setEffectiveEnd(Date effectiveEnd)
    {
        this.effectiveEnd = effectiveEnd;
    }

    public Date getEffectiveEnd()
    {
        return effectiveEnd;
    }
    public void setEffectiveLeft(Long effectiveLeft)
    {
        this.effectiveLeft = effectiveLeft;
    }

    public Long getEffectiveLeft()
    {
        return effectiveLeft;
    }

    public String getIsPassed() {
        return isPassed;
    }

    public void setIsPassed(String isPassed) {
        this.isPassed = isPassed;
    }

    public String getExamDateSort() {
        return examDateSort;
    }

    public void setExamDateSort(String examDateSort) {
        this.examDateSort = examDateSort;
    }

    public String getEffectiveStartSort() {
        return effectiveStartSort;
    }

    public void setEffectiveStartSort(String effectiveStartSort) {
        this.effectiveStartSort = effectiveStartSort;
    }

    public String getEffectiveEndSort() {
        return effectiveEndSort;
    }

    public void setEffectiveEndSort(String effectiveEndSort) {
        this.effectiveEndSort = effectiveEndSort;
    }

    public void setDeptList(List deptList) {
        this.deptList = deptList;
    }

    public String getIsCertified() {
        return isCertified;
    }

    public void setIsCertified(String isCertified) {
        this.isCertified = isCertified;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("userName", getUserName())
                .append("userId", getUserId())
                .append("deptId", getDeptId())
                .append("certificateType", getCertificateType())
                .append("certificateName", getCertificateName())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("isDeleted", getIsDeleted())
                .append("certificateLevel", getCertificateLevel())
                .append("postType", getPostType())
                .append("examDate", getExamDate())
                .append("theoryScore", getTheoryScore())
                .append("practiceScore", getPracticeScore())
                .append("totalScore", getTotalScore())
                .append("effectiveStart", getEffectiveStart())
                .append("effectiveEnd", getEffectiveEnd())
                .append("effectiveLeft", getEffectiveLeft())
                .append("isCertified",getIsCertified())
                .toString();
    }
}
