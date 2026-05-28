package cn.wilmar.mdm.domain.dto;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 成本中心明细
 * @date 2025/9/2 13:28
 */
@Data
public class CostCenterDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 成本中心代码
     */
    @Alias("KOSTL")
    @JsonProperty("KOSTL")
    private String costCenter;

    /**
     * 成本中心描述
     */
    @Alias("LTEXT")
    @JsonProperty("LTEXT")
    private String costCenterTxt;

    /**
     * 成本中心类型
     */
    @Alias("KOSAR")
    @JsonProperty("KOSAR")
    private String costCenterType;

    /**
     * 成本中心组代码
     */
    @Alias("KHINR")
    @JsonProperty("KHINR")
    private String costCenterGroup;

    /**
     * 成本中心组描述
     */
    @Alias("DESCRIPT")
    @JsonProperty("DESCRIPT")
    private String costCenterGroupTxt;

    /**
     * 公司代码
     */
    @Alias("BUKRS")
    @JsonProperty("BUKRS")
    private String companyCode;

    /**
     * 成本中心负责人
     */
    @Alias("VERAK")
    @JsonProperty("VERAK")
    private String costCenterLeader;

    /**
     * 成本中心部门
     */
    @Alias("ABTEI")
    @JsonProperty("ABTEI")
    private String costCenterDepartment;

    /**
     * 生效日期
     */
    @Alias("DATAB")
    @JsonProperty("DATAB")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date effectiveDate;

    /**
     * 失效日期
     */
    @Alias("DATBI")
    @JsonProperty("DATBI")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expiryDate;

    /**
     * 实际初级成本的冻结标志
     */
    @Alias("BKZKP")
    @JsonProperty("BKZKP")
    private String actualPrimaryCostFreezeFlag;

    /**
     * 实际次级成本的冻结标志
     */
    @Alias("BKZKS")
    @JsonProperty("BKZKS")
    private String actualSecondaryCostsFreezeFlag;

    /**
     * 计划初级成本冻结标志
     */
    @Alias("PKZKP")
    @JsonProperty("PKZKP")
    private String planPrimaryCostFreezeFlag;

    /**
     * 计划次级成本冻结标志
     */
    @Alias("PKZKS")
    @JsonProperty("PKZKS")
    private String planSecondaryCostFreezeFlag;

    /**
     * 实际收入登记的冻结标志
     */
    @Alias("BKZER")
    @JsonProperty("BKZER")
    private String actualIncomeFreezeFlag;
    /**
     * 计划收入冻结标志
     */
    @Alias("PKZER")
    @JsonProperty("PKZER")
    private String planIncomeFreezeFlag;
}
