package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;

@TableName(value = "mdm_sap_material_evaluate")
@Data
public class MdmSapMaterialEvaluate extends BaseEntity {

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
     * 评估范围4
     */
    private String bwkey;

    /**
     * 价格单位6
     */
    private String peinh;

    /**
     * 评估类型10
     */
    private String bwtar;

    /**
     * 移动平均价格/周期单价13
     */
    private String verpr;

    /**
     * 标准价格13
     */
    private String stprs;

    /**
     * 评估类4
     */
    private String bklas;

    /**
     * 评估类别1
     */
    private String bwtty;
}
