package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 对账平台-行项目流程信息
 * @author yangmingrui
 * @TableName acrc_form_item_process
 */
@TableName(value = "acrc_form_item_process")
@Data
public class AcrcFormItemProcess extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对账批次数据行项目主键
     */
    private Long itemId;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 流程类型
     */
    private String procType;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 单据编号
     */
    private String businessId;

    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    private String dataCatg;

}