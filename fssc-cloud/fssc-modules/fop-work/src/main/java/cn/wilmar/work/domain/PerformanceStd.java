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
 * 标准单设置对象 work_performance_std
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Data
public class PerformanceStd extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 标准单量目标值 */
    @Excel(name = "标准单量目标值")
    private BigDecimal stdOrderQtyTarget;

    /** 适用单据类型 */
    @Excel(name = "适用单据类型")
    private String applyBillType;

    /** 适用单据类型编码（与 applyBillType 对应，支持 ; 分隔） */
    private String applyBillTypeCode;

    /** 部门 */
    private String dept;

    /** 状态 */
    private String status;

    /** 审核节点 */
    @Excel(name = "审核节点")
    private String currentNode;

    /** 生效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "生效日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date effectiveDate;

    /** 失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "失效日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expireDate;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
