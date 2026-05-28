package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.RpaJiralist;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 问题分析Mapper接口
 *
 * @author kongjie
 * @date 2024-12-17
 */
public interface RpaJiralistMapper extends BaseMapper<RpaJiralist>
{
    /**
     * 查询问题分析
     *
     * @param id 问题分析主键
     * @return 问题分析
     */
    public RpaJiralist selectRpaJiralistById(String id);

    /**
     * 查询问题分析列表
     *
     * @param rpaJiralist 问题分析
     * @return 问题分析集合
     */
    public List<RpaJiralist> selectRpaJiralistList(RpaJiralist rpaJiralist);

    /**
     * 新增问题分析
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    public int insertRpaJiralist(RpaJiralist rpaJiralist);

    /**
     * 修改问题分析
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    public int updateRpaJiralist(RpaJiralist rpaJiralist);

    /**
     * 删除问题分析
     *
     * @param id 问题分析主键
     * @return 结果
     */
    public int deleteRpaJiralistById(Long id);

    /**
     * 批量删除问题分析
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRpaJiralistByIds(Long[] ids);

    /**
     * 批量归档问题分析
     *
     * @param ids 需要归档的数据主键集合
     * @return 结果
     */
    public int pigeonholeRpaJiralistByIds(String[] ids);
}
