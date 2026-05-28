package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 客户数据推送记录表
 * @TableName sys_cust_data_log
 */
@TableName(value ="sys_cust_data_log")
@Data
public class SysCustDataLog extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 传输批次号
     */
    private String cspch;

    /**
     * 数量
     */
    private Integer znum;

    /**
     * esb的唯一标识
     */
    private String transId;

    /**
     * 类型;实际存储值为行项目表名
     */
    private String ztype;

    /**
     * 推送结果：s-成功；e-失败
     */
    private String zresult;

    /**
     * 源系统
     */
    private String sourceSysId;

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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}