package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapProjectTeam;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_project_team(SAP归属项目组)】的数据库操作Service
 * @createDate 2025-02-26 14:56:55
 */
public interface IMdmSapProjectTeamService extends IService<MdmSapProjectTeam> {

    /**
     * @MethodName: listAll
     * @Description: 查询所有归属项目组
     * @Author: yangmingrui
     * @Date: 2025/2/26 14:59
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapProjectTeam>
     */
    List<MdmSapProjectTeam> listAll();

    boolean saveBatch(List<MdmSapProjectTeam> mdmSapProjectTeamList);

}
