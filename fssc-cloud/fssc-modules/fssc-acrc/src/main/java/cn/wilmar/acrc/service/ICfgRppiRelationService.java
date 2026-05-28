package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgRppiRelation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_rppi_relation(强制关联价策配置表)】的数据库操作Service
 * @createDate 2024-05-14 15:43:07
 */
public interface ICfgRppiRelationService extends IService<CfgRppiRelation> {
    /*
     * @Description 是否强控关联价策
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param busType 业务类型：1.0或2.0
     * @param kvgr3 客户组3-客户中类
     * @param zkhxldm 客户小类
     * @return cn.wilmar.acrc.domain.CfgRppiRelation
     * @Author xinpu
     * @Date 2024-05-14 15:58
     */
    boolean isRppiRelation(String vkorg, String bu, String busType, String kvgr3, String zkhxldm);

    /**
     * 查询强制关联价策配置列表（按销售组织和事业部筛选）
     *
     * @param vkorg 销售组织
     * @param bu    事业部
     * @return 数据列表
     */
    List<CfgRppiRelation> selectPageList(String vkorg, String bu);

    /**
     * 新增强制关联价策配置
     *
     * @param cfgRppiRelation 配置信息
     * @return 结果
     */
    boolean insertCfgRppiRelation(CfgRppiRelation cfgRppiRelation);

    /**
     * 修改强制关联价策配置
     *
     * @param cfgRppiRelation 配置信息
     * @return 结果
     */
    boolean updateCfgRppiRelation(CfgRppiRelation cfgRppiRelation);

    /**
     * 删除强制关联价策配置
     *
     * @param id 配置ID
     * @return 结果
     */
    boolean deleteCfgRppiRelationById(Long id);

}
