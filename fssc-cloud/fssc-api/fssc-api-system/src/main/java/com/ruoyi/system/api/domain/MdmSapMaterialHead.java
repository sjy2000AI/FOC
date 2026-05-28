package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.system.api.domain.vo.MdmSapMaterialAttrVO;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 物料主数据ZSGMM016
 *
 * @TableName mdm_sap_material_head
 */
@TableName(value = "mdm_sap_material_head")
@Data
public class MdmSapMaterialHead extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料的税分类
     */
    @JsonProperty("zmat_qm002")
    @Alias("zmat_qm002")
    private String zmatQm002;

    /**
     * 跨分销链物料状态
     */
    private String mstav;

    /**
     * 温度条件的描述
     */
    private String tbtxt;

    /**
     * mdp品牌
     */
    private String zpinp;

    /**
     * mdp品种
     */
    private String zpinz;

    /**
     * mdp品类
     */
    private String zpinl;

    /**
     * mdp定制渠道
     */
    private String zdzqd;

    /**
     * mdp归属项目组
     */
    private String zgsx;

    /**
     * mdp转基因类型
     */
    private String zzjylx;

    /**
     * 保质期
     */
    private String zqperiod;

    /**
     * 保质期单位
     */
    private String zqrkz;

    /**
     * 外包装单位
     */
    private String zwunit;

    /**
     * 最小销售单位
     */
    private String zsunit;

    /**
     * 最小包装单位
     */
    private String zbunit;

    /**
     * 品牌描述
     */
    private String pptxt;

    /**
     * 一级编号
     */
    private String yiji;

    /**
     * 一级描述
     */
    private String yijit;

    /**
     * 二级编号
     */
    private String erji;

    /**
     * 二级描述
     */
    private String erjit;

    /**
     * 跨工厂物料状态
     */
    private String mstae;

    /**
     * 物料编号
     */
    private String matnr;

    /**
     * 创建日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date ersda;

    /**
     * 对象创建者的姓名
     */
    private String ernam;

    /**
     * 删除标识符
     */
    private String lvorm;

    /**
     * 物料类型
     */
    private String mtart;

    /**
     * 物料类型描述
     */
    private String mtbez;

    /**
     * 行业部门
     */
    private String mbrsh;

    /**
     * 普通项目类别组
     */
    @JsonProperty("mtpos_mara")
    @Alias("mtpos_mara")
    private String mtposMara;

    /**
     * 物料组
     */
    private String matkl;

    /**
     * 旧物料号
     */
    private String bismt;

    /**
     * 基本计量单位
     */
    private String meins;

    /**
     * 采购订单计量单位
     */
    private String bstme;

    /**
     * 大小/量纲
     */
    private String groes;

    /**
     * 基本物料
     */
    private String wrkst;

    /**
     * 工业标准描述;(例如 ansi 或 iso)
     */
    private String normt;

    /**
     * 毛重
     */
    private BigDecimal brgew;

    /**
     * 净重
     */
    private BigDecimal ntgew;

    /**
     * 重量单位
     */
    private String gewei;

    /**
     * 业务量
     */
    private BigDecimal volum;

    /**
     * 体积单位
     */
    private String voleh;

    /**
     * 容器需求
     */
    private String behvo;

    /**
     * 存储条件
     */
    private String raube;

    /**
     * 温度条件标识
     */
    private String tempb;

    /**
     * 低层代码
     */
    private String disst;

    /**
     * 运输组
     */
    private String tragr;

    /**
     * 危险物料号
     */
    private String stoff;

    /**
     * 产品组
     */
    private String spart;

    /**
     * 长度
     */
    private BigDecimal laeng;

    /**
     * 宽度
     */
    private BigDecimal breit;

    /**
     * 高度
     */
    private BigDecimal hoehe;

    /**
     * 长度/宽度/高度的尺寸单位
     */
    private String meabm;

    /**
     * 大类编号
     */
    private String dalei;

    /**
     * 描述
     */
    private String datxt;

    /**
     * 中类编号
     */
    private String xilei;

    /**
     * 描述
     */
    private String xicht;

    /**
     * 小类编号
     */
    private String xxlei;

    /**
     * 描述
     */
    private String xxtxt;

    /**
     * 小小类编号
     */
    private String xxlei2;

    /**
     * 小小类描述
     */
    private String xxtxt2;

    /**
     * 品牌
     */
    private String pinpa;

    /**
     * 规格
     */
    private String guig;

    /**
     * 数值
     */
    private String zhonl;

    /**
     * 最短剩余货架寿命
     */
    private String mhdrz;

    /**
     * 总货架寿命
     */
    private String mhdhb;

    /**
     * 货架寿命到期日的期间标识
     */
    private String iprkz;

    /**
     * 物料的税分类
     */
    private String taxkm;

    /**
     * 是否订单包装
     */
    private String zbzlx;

    /**
     * 是否订单包装
     */
    private String maktx;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private List<MdmSapMaterialUnit> matUnitLst;

    @JsonProperty("matClassificationLst")
    @Alias("matClassificationLst")
    @TableField(exist = false)
    private List<MdmSapMaterialClassification> matClassificationLst;

    @JsonProperty("matManagementLst")
    @Alias("matManagementLst")
    @TableField(exist = false)
    private List<MdmSapMaterialAttrVO> matAttrList;

    @JsonProperty("matEvaluateLst")
    @Alias("matEvaluateLst")
    @TableField(exist = false)
    private List<MdmSapMaterialEvaluate> matEvaluateLst;

    @JsonProperty("matSalesLst")
    @Alias("matSalesLst")
    @TableField(exist = false)
    private List<MdmSapMaterialSales> matSalesLst;

    @JsonProperty("matDescriptionLst")
    @Alias("matDescriptionLst")
    @TableField(exist = false)
    private List<MdmSapMaterialDesc> matDescriptionLst;
}
