package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

import java.util.List;

/**
 * EPM作业代办派单记录对象 work_epmpending_dispatch
 * 
 * @author kongjie
 * @date 2024-01-10
 */
@Data
public class EpmpendingDispatch extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String epmpendingId;

    /** epm单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    @Excel(name = "推送轮次")
    private Integer pushTimes;

    /** 认领人 */
    @Excel(name = "认领人")
    private String userNameOwner;

    @Excel(name = "认领人描述")
    @TableField(exist = false)
    private String userNameOwnerDesc;

    /** 是否加急 1是0否 */
    @Excel(name = "是否加急", readConverterExp = "1=是,0=否")
    private String isUrgent;

    /** 加急原因 */
    @Excel(name = "加急原因")
    private String urgentReason;

    // 派单是否成功
    @Excel(name = "派单是否成功")
    private Boolean isDispatchSuccess;

    // 失败信息
    @Excel(name = "失败信息")
    private String errorMsg;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 派单人（已停用） */
    @Excel(name = "派单人")
    private String userNameDispatch;

    @Excel(name = "派单人描述")
    @TableField(exist = false)
    private String userNameDispatchDesc;

    @TableField(exist = false)
    private List<String> docuMentList;

    @Version
    private String version;

    @TableField(exist = false)
    private String createByDesc;

    private String fsscType;

}
