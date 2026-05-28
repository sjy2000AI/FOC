package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapProjectTeam;
import com.ruoyi.system.service.IMdmSapProjectTeamService;
import com.ruoyi.system.mapper.MdmSapProjectTeamMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_project_team(SAP归属项目组)】的数据库操作Service实现
* @createDate 2025-02-26 14:56:55
*/
@Service
public class MdmSapProjectTeamServiceImpl extends ServiceImpl<MdmSapProjectTeamMapper, MdmSapProjectTeam>
    implements IMdmSapProjectTeamService {

    @Cacheable(value = CacheConstants.MDM_SAP_PROJECT_TEAM, key="'list'")
    @Slave
    @Override
    public List<MdmSapProjectTeam> listAll() {
        return super.list();
    }
}




