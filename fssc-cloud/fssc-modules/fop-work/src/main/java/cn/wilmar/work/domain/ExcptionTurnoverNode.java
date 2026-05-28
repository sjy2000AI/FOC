package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.Date;

/**
 * 异常流转节点对象 work_excption_turnover_node
 * 
 * @author kongjie
 * @date 2024-08-09
 */
@Data
public class ExcptionTurnoverNode extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 轮次 */
    @Excel(name = "轮次")
    private Integer pushTimes;

    /** 节点 */
    @Excel(name = "节点")
    private Integer bussNodeId;

    /** 异常编码 */
    @Excel(name = "异常编码")
    private Integer exceptionCode;

    /** 异常信息 */
    @Excel(name = "异常信息")
    private String exceptionMsg;

    // 是否解决(1:是 0:否)
    @Excel(name = "是否解决(1:是 0:否)")
    private Boolean isSolved;

    // 审批人（员工号）
    @Excel(name = "审批人（员工号）")
    private String approver;

    // 节点审批时间
    @Excel(name = "节点审批时间")
    private Date approveTime;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

}