package cn.wilmar.work.domain;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 抽检瑕疵生成对象 work_quality_sampling_flaw
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class QualitySamplingFlaw extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 抽检单据号 */
    @Excel(name = "抽检单据号")
    private String samplingTaskNo;

    /** 业务单据号 */
    @Excel(name = "业务单据号")
    private String documentNumber;

    /** 费用小类 */
    @Excel(name = "费用小类")
    private String costClass;

    /** 校验点 */
    @Excel(name = "校验点")
    private String checkPoint;

    /** 轮次（同理瑕疵轮次） */
    @Excel(name = "轮次")
    private Long flawPushTimes;

    /** 瑕疵责任节点描述 */
    @Excel(name = "瑕疵责任节点描述")
    private String xcNodeDesc;

    /** 问题类型 */
    @Excel(name = "问题类型")
    private String issueType;

    /** 问题描述 */
    @Excel(name = "问题描述")
    private String issueDesc;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    private String remark;

    /** 单据状态 0:未生成过瑕疵 1:已生成过瑕疵 */
    private String billFlag;

}
