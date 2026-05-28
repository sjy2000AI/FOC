package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.domain.MdmHrOrgAttr;
import com.ruoyi.system.domain.MdmHrOrgBasic;
import com.ruoyi.system.domain.MdmHrOrgRelation;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC推送的HR组织信息
 * @date 2024/3/9 17:06
 */
@ApiModel(value = "SAP IDOC推送的HR组织信息")
@Data
public class MdmHrOrgVO {

    private IdocInfo idocInfo;
    /**
     * HR组织基本信息
     */
    @JsonProperty("hrom1000")
    @Alias("hrom1000")
    private List<MdmHrOrgBasic> mdmHrOrgBasicList;

    /**
     * HR组织关联关系
     */
    @JsonProperty("hrom1001")
    @Alias("hrom1001")
    private List<MdmHrOrgRelation> mdmHrOrgRelationList;

    /**
     * HR组织属性
     */
    @JsonProperty("hrom9903")
    @Alias("hrom9903")
    private List<MdmHrOrgAttr> mdmHrOrgAttrList;
}
