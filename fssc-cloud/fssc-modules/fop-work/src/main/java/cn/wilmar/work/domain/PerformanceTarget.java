package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效目标管理对象 work_performance_target
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Data
public class PerformanceTarget extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 单据类型编码 */
    private String documentTypeCode;

    /** 审核节点 */
    @Excel(name = "审核节点")
    private String currentNode;

    /** 标准单系数 */
    @Excel(name = "标准单系数")
    private String stdSglCoef;

    /** 开权限月数 */
    @Excel(name = "开权限月数")
    private String permOpenMonths;

    @Excel(name = "日处理量目标")
    private BigDecimal dailyProcessingTarget;

    /** 错误率目标 */
    @Excel(name = "错误率目标")
    private BigDecimal errRateTarget;

    /** 绩效考核处理量折算系数 */
    @Excel(name = "绩效考核处理量折算系数")
    private BigDecimal kpiProcConvCoef;

    /** 生效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "生效日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date effectiveDate;

    /** 失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "失效日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expireDate;

    /** 状态 */
    private String status;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
