package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 对账我司删除数据
 * @TableName acrc_form_sap_data_dele
 */
@TableName(value ="acrc_form_sap_data_dele")
@Data
public class AcrcFormSapDataDele {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 销售组织代码
     */
    private String salesOrg;

    /**
     * 客户代码（售达方）
     */
    private String saleTo;

    /**
     * 事业部编码
     */
    private String bu;

    /**
     * 提单
     */
    private String bolNo;

    /**
     * 提单行项目
     */
    private String bolItemNo;

    /**
     * zdf提单
     */
    private String zdfBolNo;

    /**
     * ZDF提单行项目
     */
    private String zdfBolItemNo;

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
}