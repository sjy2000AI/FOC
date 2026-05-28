package cn.wilmar.work.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 流程异常待办对象 work_process_exception_pending
 * 
 * @author shijunyi
 * @date 2025-07-07
 */
@Data
public class ProcessExceptionPending extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 流程异常类型 */
    @Excel(name = "流程异常类型")
    private String processExceptionType;

    /** 单据号码 */
    @Excel(name = "单据号码")
    private String documentNumber;

    /** 申请日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "申请日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;

    /** 申请单号 */
    @Excel(name = "申请单号")
    private String applyNumber;

    /** 公司 */
    @Excel(name = "公司")
    private String companyCode;

    /** 失败原因 */
    @Excel(name = "失败原因")
    private String failureReason;

    /** 贷项订单产线 */
    @Excel(name = "贷项订单产线")
    private String creditOrderLine;

    /** 借贷项订单号码 */
    @Excel(name = "借贷项订单号码")
    private String loanItemOrderno;

    /** 物料号 */
    @Excel(name = "物料号")
    private String materialNumber;

    /** 物料描述 */
    @Excel(name = "物料描述")
    private String materialDesc;

    /** 客户代码 */
    @Excel(name = "客户代码")
    private String client;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String clientName;

    /** 当前认领者ID */
    @Excel(name = "当前认领者ID")
    private String ownerId;

    /** 单据流转状态 */
    @Excel(name = "单据流转状态")
    private String billFlag;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
