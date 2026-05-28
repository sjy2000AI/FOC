package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.domain.*;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP HR人员主数据同步
 * @date 2024/3/9 13:29
 */
@ApiModel(value = "IDOC分发的HR人员信息")
@Data
public class MdmHrEmplVO {

    private IdocInfo idocInfo;

    /**
     * 员工入离调转信息
     */
    @JsonProperty("hrpa0000")
    @Alias("hrpa0000")
    private List<MdmHrEmplStatus> mdmHrEmplStatusList;

    /**
     * 员工基本信息
     */
    @JsonProperty("hrpa0002")
    @Alias("hrpa0002")
    private List<MdmHrEmplBasic> mdmHrEmplBasicList;

    /**
     * 员工的组织信息
     */
    @JsonProperty("hrpa0001")
    @Alias("hrpa0001")
    private List<MdmHrEmplOrg> mdmHrEmplOrgList;

    /**
     * 员工的通信信息
     */
    @JsonProperty("hrpa0105")
    @Alias("hrpa0105")
    private List<MdmHrEmplComm> mdmHrEmplCommList;

    /**
     * 员工的身份证件信息
     */
    @JsonProperty("hrpa0185")
    @Alias("hrpa0185")
    private List<MdmHrEmplIdentity> mdmHrEmplIdentityList;

    /**
     * 人员职级
     */
    @JsonProperty("hrpa9001")
    @Alias("hrpa9001")
    private List<MdmHrEmplRank> mdmHrEmplRankList;
}
