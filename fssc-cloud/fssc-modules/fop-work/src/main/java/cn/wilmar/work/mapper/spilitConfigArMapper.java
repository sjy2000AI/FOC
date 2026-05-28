package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.spilitConfigAr;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * AR单据分单规则配置Mapper接口
 * 
 * @author lujunda
 * @date 2026-02-12
 */
public interface spilitConfigArMapper extends BaseMapper<spilitConfigAr>
{
    /**
     * 查询AR单据分单规则配置
     * 
     * @param id AR单据分单规则配置主键
     * @return AR单据分单规则配置
     */
    public spilitConfigAr selectspilitConfigArById(String id);

    /**
     * 查询AR单据分单规则配置列表
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return AR单据分单规则配置集合
     */
    public List<spilitConfigAr> selectspilitConfigArList(spilitConfigAr spilitConfigAr);

    /**
     * 新增AR单据分单规则配置
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    public int insertspilitConfigAr(spilitConfigAr spilitConfigAr);

    /**
     * 修改AR单据分单规则配置
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    public int updatespilitConfigAr(spilitConfigAr spilitConfigAr);

    /**
     * 删除AR单据分单规则配置
     * 
     * @param id AR单据分单规则配置主键
     * @return 结果
     */
    public int deletespilitConfigArById(String id);

    /**
     * 批量删除AR单据分单规则配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletespilitConfigArByIds(String[] ids);
}
