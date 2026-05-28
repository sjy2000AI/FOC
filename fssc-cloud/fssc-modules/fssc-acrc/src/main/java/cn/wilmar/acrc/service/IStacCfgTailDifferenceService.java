package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacCfgTailDifference;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
* @author guofeng5
* @description 针对表【stac_cfg_tail_difference(QZ01-配置功能-赊销客户尾差金额配置)】的数据库操作Service
* @createDate 2024-02-19 16:07:07
*/
public interface IStacCfgTailDifferenceService extends IService<StacCfgTailDifference> {

    /**
     * 按事业部获取尾差配置表的尾差金额
     * key为事业部+客户组3，未配置客户组3时，key为事业部
     * @param bu
     * @return
     */
    Map<String, BigDecimal> queryTailDiffAmount(String bu);

    /**
     * key为事业部+客户中类+客户小类，未配置数据时时，key为事业部
     * @param: bu
     * @param: kvgr3
     * @param: zkhxldm
     * @return:
     */
    String genTailDiffKey(String bu, String kvgr3, String zkhxldm);

    /**
     * 是否仅支持按事业部维度
     * @param bu
     * @return
     */
    boolean isOnlyBuDimension(String bu);

    /**
     * 查询尾差金额配置列表（按事业部筛选）
     *
     * @param bu 事业部
     * @return 数据列表
     */
    List<StacCfgTailDifference> selectPageList(String bu);

    /**
     * 新增尾差金额配置
     *
     * @param stacCfgTailDifference 配置信息
     * @return 结果
     */
    boolean insertStacCfgTailDifference(StacCfgTailDifference stacCfgTailDifference);

    /**
     * 修改尾差金额配置
     *
     * @param stacCfgTailDifference 配置信息
     * @return 结果
     */
    boolean updateStacCfgTailDifference(StacCfgTailDifference stacCfgTailDifference);

    /**
     * 删除尾差金额配置
     *
     * @param id 配置ID
     * @return 结果
     */
    boolean deleteStacCfgTailDifferenceById(Long id);
}
