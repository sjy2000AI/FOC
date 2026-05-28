package cn.wilmar.mdm.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物料管理属性
 *
 * @TableName mdm_sap_material_attr
 */
@TableName(value = "mdm_sap_material_attr")
@Data
public class MdmSapMaterialAttr extends BaseEntity implements Serializable {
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
     * 业务线
     */
    private String businessLineCode;

    /**
     * 业务线描述
     */
    private String businessLineTxt;

    /**
     * 品种
     */
    private String varietyCode;

    /**
     * 品种描述
     */
    private String varietyTxt;

    /**
     * 管理类型代码
     */
    private String managementTypeCode;

    /**
     * 管理类型描述
     */
    private String managementTypeTxt;

    /**
     * 定制渠道代码
     */
    private String customChannelCode;

    /**
     * 定制渠道描述
     */
    private String customChannelTxt;

    /**
     * 品类编码
     */
    private String brandTypeCode;

    /**
     * 品类描述
     */
    private String brandTypeTxt;

    /**
     * 品牌定位编码
     */
    private String brandPositionCode;

    /**
     * 品牌定位描述
     */
    private String brandPositionTxt;

    /**
     * 产品定位编码(家乐氏)
     */
    private String kelloggProductPositionCode;

    /**
     * 产品定位描述(家乐氏)
     */
    private String kelloggProductPositionTxt;

    /**
     * 归属项目组编码
     */
    private String projectTeamCode;

    /**
     * 归属项目组描述
     */
    private String projectTeamTxt;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
