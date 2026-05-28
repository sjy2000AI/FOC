package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgSpreadBearDiffreason;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author xinpu
* @description 针对表【cfg_spread_bear_diffreason(差异承担方差异原因配置表)】的数据库操作Service
* @createDate 2024-11-05 11:13:42
*/
public interface ICfgSpreadBearDiffreasonService extends IService<CfgSpreadBearDiffreason> {

    /**
     * 查询差异原因配置列表（按差异承担方筛选）
     *
     * @param bear 差异承担方
     * @return 数据列表
     */
    List<CfgSpreadBearDiffreason> selectPageList(String bear);

    /**
     * 新增差异原因配置
     *
     * @param cfgSpreadBearDiffreason 配置信息
     * @return 结果
     */
    boolean insertCfgSpreadBearDiffreason(CfgSpreadBearDiffreason cfgSpreadBearDiffreason);

    /**
     * 修改差异原因配置
     *
     * @param cfgSpreadBearDiffreason 配置信息
     * @return 结果
     */
    boolean updateCfgSpreadBearDiffreason(CfgSpreadBearDiffreason cfgSpreadBearDiffreason);

    /**
     * 删除差异原因配置
     *
     * @param id 配置ID
     * @return 结果
     */
    boolean deleteCfgSpreadBearDiffreasonById(Long id);
}
