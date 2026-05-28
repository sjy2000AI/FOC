package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 物料销售视图数据
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value = "mdm_sap_material_sales")
@Data
public class MdmSapMaterialSales extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 分销渠道
     */
    private String vtweg;

    /**
     * 销售单位
     */
    private String vrkme;

    /**
     * 物料统计组
     */
    private String versg;

    /**
     * 科目设置组
     */
    private String ktgrm;

    /**
     * 交货工厂 (自有或外部)
     */
    private String dwerk;

    /**
     * 定价参考物料
     */
    private String pmatn;

    /**
     * 分销链的物料状态
     */
    private String vmsta;

    /**
     * 删除标识符，LOEVM=X表示删除
     */
    @TableField(exist = false)
    private String loevm;

    /**
     * 删除标识
     */
    private Integer isDel;
}
