package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgSpreadTail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author xinpu
* @description 针对表【cfg_spread_tail(价差尾差配置表)】的数据库操作Service
* @createDate 2024-05-14 15:43:07
*/
public interface ICfgSpreadTailService extends IService<CfgSpreadTail> {
    /**
     * @Description 查询尾差配置
     * @param bu 事业部
     * @param kvgr3 客户组3
     * @param zkhxldm 客户小类
     * @return java.util.List<cn.wilmar.acrc.domain.CfgSpreadTail>
     * @Author xinpu
     * @Date 2024-05-14 16:58
     */
    List<CfgSpreadTail> searchCfgSpreadTail( String bu, String kvgr3, String zkhxldm);

    /**
     * 查询价差尾差配置列表（按事业部筛选）
     *
     * @param bu 事业部
     * @return 数据列表
     */
    List<CfgSpreadTail> selectPageList(String bu);

    /**
     * 新增价差尾差配置
     *
     * @param cfgSpreadTail 配置信息
     * @return 结果
     */
    boolean insertCfgSpreadTail(CfgSpreadTail cfgSpreadTail);

    /**
     * 修改价差尾差配置
     *
     * @param cfgSpreadTail 配置信息
     * @return 结果
     */
    boolean updateCfgSpreadTail(CfgSpreadTail cfgSpreadTail);

    /**
     * 删除价差尾差配置
     *
     * @param id 配置ID
     * @return 结果
     */
    boolean deleteCfgSpreadTailById(Long id);
}
