package cn.wilmar.mdm.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * SAP成本中心主数据
 *
 * @TableName mdm_sap_cost_center
 */
@TableName(value = "mdm_sap_cost_center")
@Data
public class MdmSapCostCenter extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 成本中心代码
     */
    private String costCenter;
    /**
     * 成本中心描述
     */
    private String costCenterTxt;
    /**
     * 成本中心类型
     */
    private String costCenterType;
    /**
     * 成本中心组代码
     */
    private String costCenterGroup;
    /**
     * 成本中心组描述
     */
    private String costCenterGroupTxt;
    /**
     * 公司代码
     */
    private String companyCode;
    /**
     * 成本中心负责人
     */
    private String costCenterLeader;
    /**
     * 成本中心部门
     */
    private String costCenterDepartment;
    /**
     * 生效日期
     */
    private Date effectiveDate;
    /**
     * 失效日期
     */
    private Date expiryDate;
    /**
     * 删除标记(0-正常，1-删除)
     */
    private Integer deleteFlag;
}

