package cn.wilmar.work.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 改善措施实体对象 work_flawpending_improve_copy
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Data
public class FlawpendingImproveCopy extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String processNumber;

    /** 是否需要影响消除 */
    @Excel(name = "是否需要影响消除")
    private String isMitigationNeeded;

    /** 影响消除措施 */
    @Excel(name = "影响消除措施")
    private String impactElimMeasures;

    /** 改善类型 */
    @Excel(name = "改善类型")
    private String improveType;

    /** 部门改善措施及动作 */
    @Excel(name = "部门改善措施及动作")
    private String improveMeasures;

    /** 落地动作 */
    @Excel(name = "落地动作")
    private String implementationAction;

    /** 措施责任人/落地负责人 */
    @Excel(name = "措施责任人/落地负责人")
    private String ameliorationResp;

    /** 预计完成日期/落地计划时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "预计完成日期/落地计划时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date estFinishDate;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
