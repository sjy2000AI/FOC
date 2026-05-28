package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 回款明细信息来源，账期控制类型，清账方式映射表
 */
@TableName(value ="mdm_rule_cam_info")
@Data
public class MdmRuleCamInfo implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 账期控制类型
     */
    private String avCredit;

    /**
     * 回款明细信息来源
     */
    private String inforSources;

    /**
     * 清账方式
     */
    private String cam;

    /**
     * 是否触发回款流程
     */
    private String triggerProcess;

    /**
     * 客户清账属性
     */
    private String kunnrAttr;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}